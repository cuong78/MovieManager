import { ApiService } from "./apiService";

const feedbackApi = new ApiService<any, any, any, any>();
const mainEndpoint = "/api/feedbacks";

export const apiCreateFeedback = (data: any) => feedbackApi.customPost(mainEndpoint, data);
export const apiCreateFeedbackByBooking = (bookingId: string, data: any) => feedbackApi.customPost(`${mainEndpoint}/${bookingId}`, data);
export const apiGetMovieFeedbacks = (movieId: number, page = 0, size = 10, rating?: number) => {
  const params: any = { page, size };
  if (rating) params.rating = rating;
  return feedbackApi.customGet(`${mainEndpoint}/movie/${movieId}`, params);
};
export const apiReplyToFeedback = (feedbackId: number, data: { reply: string }) => feedbackApi.customPost(`/api/feedbacks/${feedbackId}/reply`, data);
export const apiDeleteReplyToFeedback = (feedbackId: number) => feedbackApi.customDelete(`/api/feedbacks/${feedbackId}/admin-reply`);
export const apiHideFeedback = (feedbackId: number) => feedbackApi.customPost(`${mainEndpoint}/${feedbackId}/hide`);
export const apiDeleteFeedback = (feedbackId: number) => feedbackApi.customDelete(`${mainEndpoint}/${feedbackId}`);
export const apiFilterFeedbacks = (params: { minRating: number, maxRating: number, from: string, to: string }) => feedbackApi.customGet(`${mainEndpoint}/filter`, params);
export const apiUnhideFeedback = (feedbackId: number) => feedbackApi.customPost(`${mainEndpoint}/${feedbackId}/unhide`);
export const apiGetFeedbacksByUser = (userId: number) => feedbackApi.customGet(`${mainEndpoint}/user/${userId}`);
export const apiGetMyFeedbacks = (page = 0, size = 10) => feedbackApi.customGet(`${mainEndpoint}/me`, { page, size });
export const apiGetMovieFeedbackSummary = (keyword = '', page = 0, size = 10) =>
  feedbackApi.customGet(`/api/feedbacks/movie-summary`, { keyword, page, size });
export const apiGetMovieFeedbackDetail = (movieId: number, page = 0, size = 10, filter: { rating?: number|string, fromDate?: string, toDate?: string } = {}) =>
  feedbackApi.customPost(`/api/feedbacks/movie/${movieId}/filter/${page}?size=${size}`, filter); 