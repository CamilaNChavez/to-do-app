export class TokenStorage {

  private static TOKEN_KEY = 'token';

  public setToken(token: string): void {
    localStorage.setItem(TokenStorage.TOKEN_KEY, token);
  }

  public getToken(): string {
    return localStorage.getItem(TokenStorage.TOKEN_KEY) || '';
  }

  public clearToken(): void {
    localStorage.removeItem(TokenStorage.TOKEN_KEY);
  }

}
