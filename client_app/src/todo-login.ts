const IDENTITY_PROVIDER_URL = 'http://localhost:8090/api/v1';

const login = async (email: string, password: string): Promise<void> => {
  const response = await fetch(`${IDENTITY_PROVIDER_URL}/auth/token`, {
    method: 'POST',
    mode: 'cors',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ email, password })
  });

  if (!response.ok) {
    let message = 'Anmeldung fehlgeschlagen.';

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

  const data = await response.json();

  localStorage.setItem('token', data.token);
  window.location.href = '/';
};

const form = document.querySelector('#loginForm') as HTMLFormElement;
const errorElement = document.querySelector('#loginError') as HTMLElement;

form.addEventListener('submit', async (event) => {
  event.preventDefault();

  errorElement.textContent = '';
  errorElement.classList.add('d-none');

  const emailElement = document.querySelector('#email') as HTMLInputElement;
  const passwordElement = document.querySelector('#password') as HTMLInputElement;

  try {
    await login(emailElement.value, passwordElement.value);
  } catch (error) {
    errorElement.textContent =
      error instanceof Error
        ? error.message
        : 'Anmeldung fehlgeschlagen.';

    errorElement.classList.remove('d-none');
  }
});
