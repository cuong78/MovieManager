import {
    apiCreateMovie,
    apiDeleteMovie,
    apiGetAllMovies,
    apiUpdateMovie,
    apiGetMoviesById,
    apiGetUpcomingMovies,
    apiGetComingSoonMovies,
    apiGetTopBookedMovies,
    apiSearchMovie,
    apiGetBookingCounts, apiGetShowtimeByMovieId, apiGetMovieDetailById,
    apiSoftDeleteMovie
} from '../../apis/index.ts';
import {
    AddMovieRequest, BookingCountsResponse, MovieDataResponse,
    MovieDetailResponse,
    MovieResponse,
    ShortMovieDataResponse, ShowTimeDates,
    UpdateMovieRequest
} from '../../interfaces/index.ts';
import { useState } from 'react';

export const useMovieShowtime = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [dates, setDates] = useState<ShowTimeDates[] | null>(null);
    const [movieDetail, setMovieDetail] = useState<MovieDetailResponse | null>(null);

    const fetchShowtimeDates = async (movieId: string) => {
        try {
            setIsLoading(true);
            const result = await apiGetShowtimeByMovieId(movieId);
            if (result) {
                setDates(result);
            }
        } finally {
            setIsLoading(false);
        }
    };

    const fetchMovieDetail = async (movieId: string) => {
        try {
            setIsLoading(true);
            const response = await apiGetMovieDetailById(movieId);
            if (response) {
                setMovieDetail(response);
            }
        } finally {
            setIsLoading(false);
        }
    }

    return {
        isLoading,
        dates,
        movieDetail,
        fetchShowtimeDates,
        fetchMovieDetail
    };
};


export const useMovieList = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [movies, setMovies] = useState<MovieResponse[]>();
    const [upComingMovies, setUpComingMovies] = useState<ShortMovieDataResponse>();
    const [comingSoonMovies, setComingSoonMovies] = useState<ShortMovieDataResponse>();
    const [topBookedMovies, setTopBookedMovies] = useState<ShortMovieDataResponse>();
    // const [searchMovies, setSearchMovies] = useState<MovieResponse[]>();
    const [movieCount, setMovieCount] = useState<number>(0);
    const [bookingCounts, setBookingCounts] = useState<BookingCountsResponse | null>(null);

    const fetchAllMovies = async (page: number) => {
        try {
            setIsLoading(true);
            const response: MovieDataResponse = await apiGetAllMovies(page, 10);
            if (response) {
                setMovies(response.movies);
                setMovieCount(response.movieCount);
            }

        } finally {
            setIsLoading(false);
        }
    };

    const fetchUpcomingMovies = async (page: number, size: number) => {
        try {
            setIsLoading(true);
            const response = await apiGetUpcomingMovies(page, size);
            if (response) {
                setUpComingMovies(response);
            }
        } finally {
            setIsLoading(false);
        }
    }

    const fetchComingSoonMovies = async (page: number, size: number) => {
        try {
            setIsLoading(true);
            const response = await apiGetComingSoonMovies(page, size);
            if (response) {
                setComingSoonMovies(response);
            }

        } finally {
            setIsLoading(false);
        }
    }

    const fetchTopBookedMovies = async () => {
        try {
            setIsLoading(true);
            const response = await apiGetTopBookedMovies();
            if (response) {
                setTopBookedMovies(response);
            }

        } finally {
            setIsLoading(false);
        }
    }

    const fetchSearchMovie = async (keyWord: string, type: string, page: number, size: number) => {

        setIsLoading(true);
        const response = await apiSearchMovie(keyWord, type, page, size);
        setIsLoading(false);
        if (response) {
                setMovies(response.movies);
                setMovieCount(response.movieCount);
            return true;
        }
        return false;

    }

    const fetchBookingCounts = async (page: number) => {
        try {
            setIsLoading(true);
            const response = await apiGetBookingCounts(page, 10);
            if (response) {
                setBookingCounts(response);
            }

        } finally {
            setIsLoading(false);
        }
    }

    return {
        isLoading,
        movies,
        upComingMovies,
        comingSoonMovies,
        topBookedMovies,
        // searchMovies,
        movieCount,
        bookingCounts,
        fetchAllMovies,
        fetchUpcomingMovies,
        fetchComingSoonMovies,
        fetchTopBookedMovies,
        fetchSearchMovie,
        fetchBookingCounts
    }

}

export const useMovieCRUD = () => {
    const [isLoading, setIsLoading] = useState(false);
    const [movieDetail, setMovieDetail] = useState<MovieDetailResponse | null>(null);

    const fetchMovieDetail = async (movie_id: string) => {
        try {
            setIsLoading(true);
            const response = await apiGetMoviesById(movie_id);
            if (response) {
                setMovieDetail(response);
            }
        } finally {
            setIsLoading(false);
        }
    };

    const fetchCreateMovies = async (data: AddMovieRequest) => {
        try {
            setIsLoading(true);
            await apiCreateMovie(data);
        } finally {
            setIsLoading(false);
        }
    };

    const fetchUpdateMovies = async (movie_id: string, data: UpdateMovieRequest) => {
        try {
            setIsLoading(true);
            await apiUpdateMovie(movie_id, data);
        } finally {
            setIsLoading(false);
        }
    };

    const fetchSoftDeleteMovies = async (movie_id: string) => {
        try {
            setIsLoading(true);
            await apiSoftDeleteMovie(movie_id);
        } finally {
            setIsLoading(false);
        }
    };

    const fetchDeleteMovies = async (movie_id: string, checkCancel: number) => {
        try {
            setIsLoading(true);
            return await apiDeleteMovie(movie_id, checkCancel);
        } finally {
            setIsLoading(false);
        }
    };

    return {
        isLoading,
        movieDetail,
        fetchMovieDetail,
        fetchCreateMovies,
        fetchUpdateMovies,
        fetchSoftDeleteMovies,
        fetchDeleteMovies
    };
};
