import {TodoTableManager} from "./ui/todo-table-manager.js";
import {TodoService} from "./service/todo-service.js";
import {MessageManager} from "./ui/message-manager.js";
import {TodoModalDialog} from "./ui/todo-modal-dialog.js";
import {TodoOrder} from "./model/todo-order.js";
import {TodoFilter} from "./model/todo-filter.js";
import {TokenStorage} from "./util/token-storage.js";

const BASE_API_URL = 'http://localhost:8081';

const messageContainer = document.querySelector('.message-container') as HTMLElement;
const todoTableContainer = document.querySelector('.todo-table-container') as HTMLElement;

const todoService = new TodoService(BASE_API_URL);

const tokenStorage = new TokenStorage();

const messageManager = new MessageManager(messageContainer);

const todoTableManager = TodoTableManager.render(todoTableContainer, async (filter, order) => {
  await refreshTodos(filter, order);
});

const refreshTodos = async (filter: TodoFilter, order: TodoOrder) => {
  await todoTableManager.clear();
  const todos = await todoService.getAll(filter, order);
  await todoTableManager.addAll(
    todos,
    async (todo) => {
      TodoModalDialog.openEdit(
        todo,
        async (todo) => {
          try {
            await todoService.update(todo);
            await refreshTodos(filter, order);
          } catch (error) {
            messageManager.showError(error);
          }
        }
      );
    },
    async (todo) => {
      try {
        await todoService.delete(todo);
        await refreshTodos(filter, order);
      } catch (error) {
        messageManager.showError(error);
      }
    },
    async (todo) => {
      try {
        await todoService.updateStatus(todo);
        await refreshTodos(filter, order);
      } catch (error) {
        messageManager.showError(error);
      }
    }
  );
}

const newTodoButton = document.querySelector('.btn-new-todo') as HTMLButtonElement;

newTodoButton.addEventListener('click', () => {
  TodoModalDialog.open(
    async (todo) => {
      try {
        await todoService.create(todo);
        await refreshTodos(todoTableManager.getFilter(), todoTableManager.getOrder());
      } catch (error) {
        messageManager.showError(error);
      }
    }
  )
});


const logoutButton = document.querySelector('.btn-logout') as HTMLElement;

logoutButton.addEventListener('click', () => {
  tokenStorage.clearToken();

  if (!tokenStorage.getToken()) {
    window.location.href = '/login.html';
    return;
  }
});

document.addEventListener('DOMContentLoaded', () => {
  if (!tokenStorage.getToken()) {
    window.location.href = '/login.html';
    return;
  }

  refreshTodos(todoTableManager.getFilter(), todoTableManager.getOrder());

});
