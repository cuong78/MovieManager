import React, { useEffect, useState } from "react";
import MovieTable from "./MovieTable";
import AddMovieModal from "./AddMovieModal";
import UpdateMovieModal from "./UpdateMovieModal";
import MovieDetailModal from "./MovieDetailModal";
import { useMovieList, useMovieCRUD } from "../../hooks/index";

const MoviesManageContainer: React.FC = () => {
  const {
    fetchAllMovies,
    fetchSearchMovie,
    isLoading: loadMovies,
    movies,
    movieCount,
  } = useMovieList();
  const { fetchSoftDeleteMovies } = useMovieCRUD();
  const {
    fetchMovieDetail,
    movieDetail,
    isLoading: loadingDetail,
  } = useMovieCRUD();

  const [currentPage, setCurrentPage] = useState(1);
  const [addVisible, setAddVisible] = useState(false);
  const [editVisible, setEditVisible] = useState(false);
  const [detailVisible, setDetailVisible] = useState(false);
  const [selectedId, setSelectedId] = useState<string | null>(null);

  useEffect(() => {
    fetchAllMovies(0);
  }, []);

  const handleSearch = async (val: string) => {
    if (val) {
      await fetchSearchMovie(val, "UpComing", 0, 10);
    } else {
      await fetchAllMovies(0);
    }
  };
  const handlePageChange = (page: number) => {
    setCurrentPage(page);
    fetchAllMovies(page - 1);
  };
  const reload = () => {
    fetchAllMovies(currentPage - 1);
  };

  const onDelete = async (moavieId: string) => {
    await fetchSoftDeleteMovies(moavieId).then(() =>
      fetchAllMovies(currentPage - 1)
    );
  };

  return (
    <>
      <MovieTable
        movies={movies || []}
        loading={loadMovies}
        total={movieCount}
        currentPage={currentPage}
        onSearch={handleSearch}
        onPageChange={handlePageChange}
        onAdd={() => setAddVisible(true)}
        onEdit={(id) => {
          setSelectedId(id);
          setEditVisible(true);
        }}
        onDetail={async (id) => {
          await fetchMovieDetail(id);
          setDetailVisible(true);
        }}
        onDelete={onDelete}
      />

      <AddMovieModal
        visible={addVisible}
        onClose={() => {
          setAddVisible(false);
          reload();
        }}
      />
      <UpdateMovieModal
        visible={editVisible}
        movieId={selectedId}
        onClose={() => {
          setEditVisible(false);
          reload();
        }}
      />
      <MovieDetailModal
        visible={detailVisible}
        detail={movieDetail}
        loading={loadingDetail}
        onClose={() => setDetailVisible(false)}
      />
    </>
  );
};

export default MoviesManageContainer;
