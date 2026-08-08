package de.thm.mni.ip.user.api;

import de.thm.mni.ip.user.api.dto.CreateUser;
import de.thm.mni.ip.user.api.dto.UpdateUser;
import de.thm.mni.ip.user.api.dto.UserResponse;
import de.thm.mni.ip.user.model.User;
import de.thm.mni.ip.user.service.UserService;
import io.vertx.core.json.Json;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

/**
 * UserApi provides endpoints for managing users.
 * It handles user creation, retrieval, updating, and deletion.
 */
public class UserApi {
  private static final System.Logger LOGGER = System.getLogger(UserApi.class.getName());

  private final UserService userService;

  /**
   * Constructs a UserApi instance with the provided UserService.
   *
   * @param userService the service for handling user-related operations
   */
  public UserApi(UserService userService) {
    if (userService == null) {
      throw new IllegalArgumentException("UserService cannot be null");
    }
    this.userService = userService;
  }

  /**
   * Appends the user-related routes to the provided router.
   *
   * @param router the router to which the routes will be added
   * @param apiBasePath the base path for the API endpoints
   */
  public void appendRouting(Router router, String apiBasePath) {
    router.post(apiBasePath + "/users").handler(this::createUser);
  }

  private void deleteUser(RoutingContext rc) {
    var id = rc.request().getParam("id");
    if (id == null) {
      rc.response().setStatusCode(400).end("Missing 'id' parameter");
      return;
    }

    UUID userId = UUID.fromString(rc.pathParam("id"));

    userService.deleteById(userId)
      .onSuccess(v -> {
        rc.response().setStatusCode(204).end();
      })
      .onFailure(err -> {
        rc.response().setStatusCode(500).end("Internal Server Error: " + err.getMessage());
      });
  }

  private void updateUser(RoutingContext rc) {
    var id = rc.pathParam("id");
    if (id == null) {
      rc.response().setStatusCode(400).end("Missing 'id' parameter");
      return;
    }

    UUID userId = UUID.fromString(id);
    var updateUserData = rc.body().asPojo(UpdateUser.class);

    userService.getById(userId)
      .map(maybeUser -> {
        if (maybeUser.isEmpty()) {
          throw new NoSuchElementException("User not found");
        }
        return maybeUser.get();
      })
      .map(foundUser -> {
        return new User(
          foundUser.getId(),
          updateUserData.email() != null ? updateUserData.email() : foundUser.getEmail(),
          foundUser.getPassword(), // Password should not be updated here
          updateUserData.firstName() != null ? updateUserData.firstName() : foundUser.getFirstName(),
          updateUserData.lastName() != null ? updateUserData.lastName() : foundUser.getLastName()
        );

      })
      .flatMap(userService::update)
      .onSuccess(v -> {
        rc.response().setStatusCode(204).end();
      })
      .onFailure(err -> {
        rc.response().setStatusCode(500).end("Internal Server Error: " + err.getMessage());
      });
  }

  private void createUser(RoutingContext rc) {
    final CreateUser createUser;

    try {
      createUser = rc.body().asPojo(CreateUser.class);
    } catch (Exception e) {
      sendError(rc, 400, "Invalid request body");
      return;
    }

    if (
      createUser.email() == null ||
        createUser.email().isBlank() ||
        createUser.password() == null ||
        createUser.password().isBlank() ||
        createUser.firstName() == null ||
        createUser.firstName().isBlank() ||
        createUser.lastName() == null ||
        createUser.lastName().isBlank()
    ) {
      sendError(rc, 400, "All fields are required");
      return;
    }

    String email = createUser.email().trim().toLowerCase();

    if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
      sendError(rc, 400, "Invalid email address");
      return;
    }

    if (createUser.password().length() < 8) {
      sendError(rc, 400, "Password must contain at least 8 characters");
      return;
    }

    userService.getByEmail(email)
      .compose(existingUser -> {
        if (existingUser.isPresent()) {
          return io.vertx.core.Future.failedFuture(
            new IllegalStateException("EMAIL_ALREADY_EXISTS")
          );
        }

        var user = new User(
          UUID.randomUUID(),
          email,
          createUser.password(),
          createUser.firstName().trim(),
          createUser.lastName().trim()
        );

        return userService.create(user);
      })
      .onSuccess(v -> {
        rc.response()
          .setStatusCode(201)
          .end();
      })
      .onFailure(err -> {
        if ("EMAIL_ALREADY_EXISTS".equals(err.getMessage())) {
          sendError(rc, 409, "Email address is already registered");
          return;
        }

        LOGGER.log(
          System.Logger.Level.ERROR,
          "Failed to create user",
          err
        );

        sendError(rc, 500, "Internal Server Error");
      });
  }

  private void getUserById(RoutingContext rc) {
    var id = rc.request().getParam("id");
    if (id == null) {
      rc.response().setStatusCode(400).end("Missing 'id' parameter");
      return;
    }

    UUID userId = UUID.fromString(rc.pathParam("id"));

    userService.getById(userId)
      .map(user -> {
        if (user.isEmpty()) {
          throw new NoSuchElementException("User not found");
        }
        return user.get();
      })
      .map(user -> new UserResponse(
        user.getId(),
        user.getEmail(),
        user.getFirstName(),
        user.getLastName()
      ))
      .onSuccess(userResponse -> {
        rc.response().setStatusCode(200).end(Json.encode(userResponse));
      })
      .onFailure(throwable -> {
        if (throwable instanceof NoSuchElementException) {
          rc.response().setStatusCode(404).end("User not found");
          return;
        } else {
          rc.response().setStatusCode(500).end("Internal Server Error");
        }
      });
  }

  private void getAllUsers(RoutingContext rc) {
    userService.getAll()
      .map(users -> {
        return users.stream().map(user -> new UserResponse(
          user.getId(),
          user.getEmail(),
          user.getFirstName(),
          user.getLastName()
        )).toList();
      })
      .onSuccess(userList -> {
        rc.response().setStatusCode(200).end(Json.encode(userList));
      })
      .onFailure(throwable -> {
        rc.response().setStatusCode(500).end("Internal Server Error" + throwable.getMessage());
      });
  }

  private void sendError(RoutingContext rc, int status, String message) {
    rc.response()
      .setStatusCode(status)
      .putHeader("Content-Type", "application/json")
      .end(Json.encode(Map.of(
        "message", message,
        "status", status
      )));
  }
}
