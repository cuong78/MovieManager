import AdminLayout from "../../../layouts/AdminLayout/AdminLayout.tsx";
import MoviesManageList from "../../../components/movie-manage/MoviesManageList.tsx";
import React from "react";

const MovieManagementPage: React.FC = () => {
  return <AdminLayout children={<MoviesManageList />} />;
};

export default MovieManagementPage;
