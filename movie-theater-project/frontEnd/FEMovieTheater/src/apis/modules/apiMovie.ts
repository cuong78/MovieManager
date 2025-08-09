import { ApiService } from "./apiService";
import {
    AddMovieRequest, BookingCountsResponse, MovieDataResponse,
    MovieDetailResponse,
    MovieResponse, ShortMovieDataResponse, ShowTimeDates,
    UpdateMovieRequest
} from "../../interfaces/modules/movie.ts";
import {toast} from "react-toastify";

export const movieApi = new ApiService<
    MovieResponse,
    MovieDetailResponse,
    AddMovieRequest,
    UpdateMovieRequest>();

const mainEndpoint = "/api/movies";

export const apiGetAllMovies : (page: number, size: number) => Promise<MovieDataResponse>
    = async (page: number, size: number) => {
    const response = await movieApi.customGet(`${mainEndpoint}/getAll`, {page: page, size: size});
    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return response.data;
    } else {
        toast.error(response?.message);
    }
}

// CRUD

export const apiGetMoviesById : (id: string) => Promise<MovieDetailResponse | null | undefined>
    = async (id: string) => {

    const response = await movieApi.customGet(`${mainEndpoint}/detail/${id}`);
    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return response.data;
    } else {
        toast.error(response?.message);
    }
}

export const apiCreateMovie: (data: AddMovieRequest) => Promise<void>
    = async (data: AddMovieRequest) => {
    const response = await movieApi.create(data, mainEndpoint)
    if (response?.statusCode === 201) {
        toast.success(response.message);
    } else {
        toast.error(response?.message);
    }
}

export const apiUpdateMovie: (movie_id: string, data: UpdateMovieRequest) => Promise<void>  = async (movie_id: string, data: UpdateMovieRequest) => {
    const response = await movieApi.update(movie_id, data, mainEndpoint);
    if (response?.statusCode === 201) {
        toast.success(response.message);
    } else {
        toast.error(response?.message);
    }
}

// 0 success
// 1 retry
// 2 cannot
//Note: Đồng bộ checkCancel
export const apiDeleteMovie: (movie_id: string, checkCancel: number) => Promise<number> = async (movie_id: string, checkCancel: number) => {
    const response = await movieApi.customDelete(`${mainEndpoint}/${movie_id}/${checkCancel}`);
    if (response?.statusCode === 200) {
        if (checkCancel === 0) {
            if (response.message === "The movie has showtimes. Are you sure you want to delete it? Please confirm the deletion.") {
                return 1;
            }else {
                toast.success(response.message);
                return 0;
            }
        }
    } else {
        toast.error(response?.message);
    }
    return 2;
}

export const apiSoftDeleteMovie: (movie_id: string) => Promise<void> = async (movie_id: string) => {
    const response = await movieApi.delete(movie_id, mainEndpoint);
    if (response?.statusCode === 200) {
        toast.success(response.message);
    } else {
        toast.error(response?.message);
    }
}

// CUSTOM nè!!!

export const apiSearchMovie: (keyWord: string, type: string, page: number, size: number) => Promise<MovieDataResponse | null | undefined>
    = async (keyWord: string, type: string, page: number, size: number) => {
    const response = await movieApi.customGet(`${mainEndpoint}/search`, {keyword: keyWord, type: type, page: page, size: size });
    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return response.data;
    } else {
        // toast.error(response?.message);
    }
};


export const apiGetUpcomingMovies: (page: number, size: number) => Promise<ShortMovieDataResponse | null | undefined>
    = async (page: number, size: number) => {
    const response = await movieApi.customGet(`${mainEndpoint}/upcomingMovies`, {page: page, size: size});
    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return response.data;
    } else {
        toast.error(response?.message);
    }
}

export const apiGetComingSoonMovies: (page: number, size: number) => Promise<ShortMovieDataResponse | null | undefined>
    = async (page: number, size: number) => {
    const response = await movieApi.customGet(`${mainEndpoint}/comingSoon`, {page: page, size: size});
    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return response.data;
    } else {
        toast.error(response?.message);
    }
}

export const apiGetTopBookedMovies: () => Promise<ShortMovieDataResponse | null | undefined> = async () => {
    const response = await movieApi.customGet(`${mainEndpoint}/topBookedMovies`);
    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return response.data;
    } else {
        toast.error(response?.message);
    }
}

export const apiGetPastBookings: () => Promise<MovieDataResponse | null | undefined> = async () => {
    const response = await movieApi.customGet(`${mainEndpoint}/pastBookings`);
    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return response.data;
    } else {
        toast.error(response?.message);
    }
}

export const apiGetPageCount: (size: number) => Promise<number | null | undefined> = async (size) => {
    const response = await movieApi.customGet(`${mainEndpoint}/page-count`, { size });
    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
}

export const apiGetBookingCounts: (page: number, size: number) => Promise<BookingCountsResponse | null | undefined> = async (page, size) => {
    // Ensure page and size are valid numbers
    const numericPage = Number(page);
    const numericSize = Number(size);

    if (isNaN(numericPage) || isNaN(numericSize)) {
        toast.error("Invalid pagination parameters");
        return null;
    }

    const response = await movieApi.customGet(`${mainEndpoint}/bookingCounts`, { 
        page: numericPage, 
        size: numericSize 
    });

    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
}

export const apiGetShowtimeByMovieId: (id: string) => Promise<ShowTimeDates[] | null | undefined> = async (id) => {
    const response = await movieApi.customGet(`${mainEndpoint}/showtimes?movieId=${id}`);
    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
}

export const apiGetMovieDetailById: (id: string) => Promise<MovieDetailResponse | null | undefined> = async (id) => {
    const response = await movieApi.customGet(`${mainEndpoint}/detail/${id}`);
    if (response?.statusCode === 200) {
        // toast.success(response.message);
        return response.data;
    } else {
        toast.error(response?.message);
        return null;
    }
}