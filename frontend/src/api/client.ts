import axios, { AxiosError, InternalAxiosRequestConfig } from 'axios';
import type { ApiError } from './types';

const apiClient = axios.create({
  baseURL: '/api',
  timeout: 30000,
});

apiClient.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    config.headers.set('Content-Type', 'application/json');
    return config;
  },
  (error: AxiosError) => {
    return Promise.reject(error);
  }
);

apiClient.interceptors.response.use(
  (response) => response,
  (error: AxiosError<ApiError>) => {
    const endpoint = error.config?.url ?? 'unknown';
    const status = error.response?.status ?? 0;
    const data = error.response?.data;

    if (error.code === 'ERR_NETWORK' || !error.response) {
      console.error(`[API] Network error on ${endpoint}`);
      return Promise.reject({
        error: 'NETWORK_ERROR',
        message: 'Network error. Check your connection.',
        status: 0,
        timestamp: new Date().toISOString(),
      } as ApiError);
    }

    console.error(
      `[API] Error ${status} on ${endpoint}:`,
      data?.message ?? error.message
    );

    const apiError: ApiError = {
      error: data?.error ?? 'UNKNOWN_ERROR',
      message: data?.message ?? 'An unexpected error occurred',
      status,
      timestamp: data?.timestamp ?? new Date().toISOString(),
    };

    return Promise.reject(apiError);
  }
);

export default apiClient;
