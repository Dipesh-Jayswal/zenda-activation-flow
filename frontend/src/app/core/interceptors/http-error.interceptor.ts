import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';
import { ApiErrorResponse } from '../models/api-error.model';

export const httpErrorInterceptor: HttpInterceptorFn = (req, next) => {
  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      const normalizedError: ApiErrorResponse =
        error.error && typeof error.error === 'object' && 'message' in error.error
          ? {
              status: error.status || 500,
              error: error.error.error || error.statusText || 'Error',
              message: error.error.message || 'An unexpected error occurred',
              fieldErrors: error.error.fieldErrors || {},
              path: error.error.path,
              timestamp: error.error.timestamp
            }
          : {
              status: error.status || 0,
              error: error.statusText || 'Network Error',
              message:
                error.status === 0
                  ? 'Unable to connect to the server. Please check that the backend API is running.'
                  : 'An unexpected server error occurred. Please try again.',
              fieldErrors: {}
            };

      return throwError(() => normalizedError);
    })
  );
};
