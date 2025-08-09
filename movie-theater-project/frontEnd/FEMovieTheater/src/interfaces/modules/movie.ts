export interface MovieResponse extends ShortMovieResponse {
    releaseDate: string;
    productionCompany: string;
    version: string;
    trailerUrl: string;
    purchasePrice: number;
    purchaseDate: string;
}

export interface MovieDataResponse extends ShortMovieResponse {
    movies: MovieResponse[];
    movieCount: number;
}

export interface MovieDetailResponse extends MovieResponse {
    director: string;
    actors: string[];
    description: string;
}

export interface NowShowingMovie extends MovieResponse {
    startTime: string;
    showtimeId: string;
}


export interface BookingCountsResponse {
    movieId: string;
    title: string;
    releaseDate: string;
    posterUrl: string;
    bookingCount: string;
}

export interface ShortMovieResponse {
    movieId: string;
    title: string;
    posterUrl: string;
    ageRating: string;
    rating: number;
    genres: string[];
    runningTime: string;
    showtimes: string[];
}

export interface ShortMovieDataResponse {
    movies: ShortMovieResponse[];
    movieCount: number;
}

export interface AddMovieRequest {
    title: string;
    releaseDate: string;
    productionCompany: string;
    runningTime: string;
    version: string;
    director: string;
    actors: string;
    genres: string[];
    trailerUrl: string;
    description: string;
    ageRating: string;
    posterUrl: string;
    rating: string;
    purchasePrice: number;
    purchaseDate: string;
}

export interface UpdateMovieRequest {
    title: string;
    releaseDate: string;
    productionCompany: string;
    runningTime: string;
    version: string;
    director: string;
    actors: string;
    genres: string[];
    trailerUrl: string;
    description: string;
    ageRating: string;
    posterUrl: string;
    rating: string;
    purchasePrice: number;
    purchaseDate: string;
}

export type SortOption = 'title' | 'rating' | 'showtime';
export type FilterOption = 'all' | 'action' | 'comedy' | 'drama' | 'horror' | 'sci-fi';

export interface ShowTimeDates {
    date: string,
    showTimes: ShowTime[]
}

export interface ShowTime {
    time: string;
    showtimeId: string;
}