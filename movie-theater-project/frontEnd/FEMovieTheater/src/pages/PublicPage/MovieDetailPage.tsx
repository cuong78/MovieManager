import React, {useEffect} from "react";
import AutoLayout from "../../layouts/Layout.tsx";
import { useParams} from "react-router-dom";
import {Sidebar} from "../../components/Movie/Banner.tsx";
import {useMovieList} from "../../hooks/modules/useMovie.ts";
import {MovieDetailInfo} from "../../components/Movie/MovieDetailInfo.tsx";

const MovieDetailPage: React.FC = () => {

    const { id } = useParams<{ id: string }>();
    const { upComingMovies, fetchUpcomingMovies} = useMovieList();
    // const navigate = useNavigate();

    useEffect(() => {
        fetchUpcomingMovies(0, 12).then();
    }, []);

    return (
        <AutoLayout child={
            <>
                {/*<p style={{*/}
                {/*    display: "flex",*/}
                {/*    gap: "5px",*/}
                {/*    fontFamily: "roboto",*/}
                {/*    alignItems: "center",*/}
                {/*    padding: '10px 200px 0 200px'*/}
                {/*}}>*/}
                {/*    <a onClick={() => navigate("/home")} style={{color: "#0050bf"}}>Home</a>*/}
                {/*    <span> {'»'} </span>*/}
                {/*    <span>Movies Detail</span>*/}
                {/*</p>*/}
                <div style={{display: "flex", justifyContent: "center", width: "100%"}}>
                    <div style={{width: "70%", padding: "20px", display: "flex", gap: "20px", minHeight: "700px"}}>
                        {id && (
                            <MovieDetailInfo movieId={id}/>
                        )}
                        {upComingMovies && (
                            <Sidebar movies={upComingMovies} currentMovieId={id}/>
                        )}
                    </div>
                </div>
            </>
        }/>
    );
}
// <AutoLayout child={<MovieDetailInfo/>}/>


export default MovieDetailPage;