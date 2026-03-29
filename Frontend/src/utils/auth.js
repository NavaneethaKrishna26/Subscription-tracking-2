export function getUserRole() {
  const token = localStorage.getItem('jwt_token');
  if (!token) return null;
  try {
    const payload = JSON.parse(atob(token.split('.')[1]));
    return payload.role || payload.authorities || null;
  } catch (e) {
    return null;
  }
}

export function isAdmin() {
  const role = getUserRole();
  return Array.isArray(role)
    ? role.includes('ROLE_ADMIN')
    : role === 'ROLE_ADMIN';
}

export function getUsername() {
  const token = localStorage.getItem('jwt_token');
  if (!token) return null;
  try {
    const payload = JSON.parse(atob(token.split('.')[1]));
    return payload.sub || null;
  } catch (e) {
    return null;
  }
}
