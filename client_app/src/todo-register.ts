const IDENTITY_PROVIDER_URL = 'http://localhost:8090/api/v1';

type RegisterUser = {
  email: string;
  password: string;
  firstName: string;
  lastName: string;
};

const register = async (user: RegisterUser): Promise<void> => {
  const response = await fetch(`${IDENTITY_PROVIDER_URL}/users`, {
    method: 'POST',
    mode: 'cors',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(user)
  });

  if (!response.ok) {
    let message = 'Registrierung fehlgeschlagen.';

    try {
      const error = await response.json();

      if (error.message) {
        message = error.message;
      }
    } catch {
      // Keep generic error message
    }

    throw new Error(message);
  }
};

const form = document.querySelector(
  '#registerForm'
) as HTMLFormElement;

const errorElement = document.querySelector(
  '#registerError'
) as HTMLElement;

form.addEventListener('submit', async (event) => {
  event.preventDefault();

  errorElement.textContent = '';
  errorElement.classList.add('d-none');

  const firstName = (
    document.querySelector('#firstName') as HTMLInputElement
  ).value.trim();

  const lastName = (
    document.querySelector('#lastName') as HTMLInputElement
  ).value.trim();

  const email = (
    document.querySelector('#email') as HTMLInputElement
  ).value.trim();

  const password = (
    document.querySelector('#password') as HTMLInputElement
  ).value;

  const passwordConfirm = (
    document.querySelector('#passwordConfirm') as HTMLInputElement
  ).value;

  if (password !== passwordConfirm) {
    errorElement.textContent =
      'Die Passwörter stimmen nicht überein.';

    errorElement.classList.remove('d-none');
    return;
  }

  try {
    await register({
      email,
      password,
      firstName,
      lastName
    });

    window.location.href = '/login.html';
  } catch (error) {
    errorElement.textContent =
      error instanceof Error
        ? error.message
        : 'Registrierung fehlgeschlagen.';

    errorElement.classList.remove('d-none');
  }
});
