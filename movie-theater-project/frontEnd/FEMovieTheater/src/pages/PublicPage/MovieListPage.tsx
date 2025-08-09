import React, {useState} from "react";
import {MovieList} from "../../components/Movie/MovieList/MovieList.tsx";
import {ComponentTitle} from "../../components/common/Text.tsx";
import {SelectMovieType} from "../../components/common/OptionToggle.tsx";
import {MainSearchBar} from "../../components/common/Input.tsx";
import UserLayout from "../../layouts/UserLayout/UserLayout.tsx";
import {useNavigate} from "react-router-dom";

const MovieListPage: React.FC = () => {

    const [viewType, setViewType] = useState<'UpComing' | 'ComingSoon'>('UpComing');
    const [searchKeyword, setSearchKeyword] = useState<string>("");
    const navigate = useNavigate();
    return (
        <UserLayout>
            <p style={{display: "flex", gap: "5px", fontFamily: "roboto", alignItems: "center", padding: '20px 200px'}}>
                <a onClick={() => navigate("/home")} style={{color: "#0050bf"}}>Home</a>
                <span> {'»'} </span>
                <span>Movies</span>
            </p>
            <ComponentTitle text={"All Movies"}/>
            <MainSearchBar keyword={searchKeyword} setSearchKeyword={setSearchKeyword}/>
            <SelectMovieType value={viewType} setValue={setViewType} label1={"Now Showing"} label2={"Coming soon"}/>
            <MovieList pageSize={12} listType={'All'} viewType={viewType} searchKey={searchKeyword}/>
        </UserLayout>
    )
}

export default MovieListPage;