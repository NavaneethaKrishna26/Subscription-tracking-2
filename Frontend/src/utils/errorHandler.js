export function getErrorMessage(error) {
  if (!error.response) return 'Unable to connect to server.';
  const { status, data } = error.response;
  switch (status) {
    case 400: return data?.message || 'Validation failed.';
    case 401: return 'Session expired. Please login again.';
    case 403: return 'Access denied.';
    case 404: return data?.message || 'Resource not found.';
    case 409: return 'Username already taken.';
    case 500: return 'Something went wrong. Please try again.';
    default:  return 'An unexpected error occurred.';
  }
}
