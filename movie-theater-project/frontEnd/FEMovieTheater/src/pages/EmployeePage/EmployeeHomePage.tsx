import React, {useEffect, useState} from 'react';
import {useMovieList} from "../../hooks/modules/useMovie.ts";
import EmployeeLayout from "../../layouts/EmployeeLayout/EmployeeLayout.tsx";
import {MovieList} from "../../components/Movie/MovieList/MovieList.tsx";
import {MainSearchBar} from "../../components/common/Input.tsx";
import {LoadingComponent} from "../../components/common/Loading.tsx";
import {ComponentTitle} from "../../components/common/Text.tsx";
import FoodList from "../../components/Food/FoodList.tsx";
import { useNavigate } from "react-router-dom";

const EmployeeHomePage: React.FC = () => {
    const { upComingMovies, fetchUpcomingMovies } = useMovieList();
    const [searchKeyword, setSearchKeyword] = useState<string>("");
    const navigate = useNavigate();

    useEffect(() => {
        fetchUpcomingMovies(0, 12).then();
    }, []);

    return (
        <EmployeeLayout
            showScanHeader
            showOrderButton
            scanActive={false}
            onOrderClick={() => navigate('/employee')}
            onScanClick={() => navigate('/employee/scan-ticket')}
        >
            {upComingMovies ? (
                <>
                    <div style={{padding: "50px 0px"}}>
                        <MainSearchBar keyword={searchKeyword} setSearchKeyword={setSearchKeyword} />
                    </div>
                    <ComponentTitle text="Movies" />
                    <MovieList key={'movie'}
                               listType={'All'}
                               viewType={'UpComing'}
                               pageSize={8}
                               searchKey={searchKeyword}
                    />
                    <ComponentTitle text="Food & Combos" />
                    <div style={{display: "flex", width: "100%", justifyContent: "center"}}>
                        <div style={{width: "60%"}}>
                            <FoodList />
                        </div>
                    </div>
                </>
            ) : (
                <>
                    <LoadingComponent type={'Component'}/>
                </>
            )}
        </EmployeeLayout>
    );
};
export default EmployeeHomePage;