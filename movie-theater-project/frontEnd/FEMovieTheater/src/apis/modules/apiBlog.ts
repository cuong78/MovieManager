import { ApiService } from "./apiService";
import { BlogPagination } from "../../interfaces/modules/blog.ts";
import { toast } from "react-toastify";

// Tạm thời không cần CRUD nên để tất cả generic là any
export const blogApi = new ApiService<any, any, any, any>();

const baseEndpoint = "/api/movie-blogs";

// NOW SHOWING
export const apiGetNowShowingBlogs = async (
  page = 1,
  size = 10
): Promise<BlogPagination | null | undefined> => {
  const response = await blogApi.customGet(`${baseEndpoint}/now-showing`, {
    page,
    size,
  });

  if (response?.statusCode === 200) {
    return response.data;
  } else {
    toast.error(response?.message);
  }
};

// COMING SOON
export const apiGetComingSoonBlogs = async (
  page = 1,
  size = 10
): Promise<BlogPagination | null | undefined> => {
  const response = await blogApi.customGet(`${baseEndpoint}/coming-soon`, {
    page,
    size,
  });

  if (response?.statusCode === 200) {
    return response.data;
  } else {
    toast.error(response?.message);
  }
};

// REVIEWS
export const apiGetReviewBlogs = async (
  page = 1,
  size = 10
): Promise<BlogPagination | null | undefined> => {
  const response = await blogApi.customGet(`${baseEndpoint}/reviews`, {
    page,
    size,
  });

  if (response?.statusCode === 200) {
    return response.data;
  } else {
    toast.error(response?.message);
  }
};
