import React from "react";
import "../../styles/global.scss";
import styles from "./module-css/Text.module.css";
import {useNavigate} from "react-router-dom";
import {MovieDetailResponse} from "../../interfaces/modules/movie.ts";
import {CalendarOutlined, ClockCircleOutlined, UserOutlined} from "@ant-design/icons";
interface ComponentTitleProps {
    text: string;
}

export const ComponentTitle: React.FC<ComponentTitleProps> = ({text}) => (
    <>
        <div className={"componentTitleFrame"}>
            <h3 className={"componentTitle"}>{text}</h3>
        </div>
    </>
);

interface DocumentTitleProps {
    text: string;
}

export const DocumentTitle: React.FC<DocumentTitleProps> = ({text}) => (
    <>
        <div className={"componentTitleFrame"}>
            <h3 className={"documentTitle"}>{text}</h3>
        </div>
    </>
);

interface AuthNavigateTitle {
    text: string;
    navigateUrl: string;
    clickText: string;
}

export const AuthNavigateTitle: React.FC<AuthNavigateTitle> = ({text, navigateUrl, clickText}) => {
    const navigate = useNavigate();
    return (
        <p className={styles.dontHaveAccountText}>
            {text}
            <a style={{color: "red", paddingLeft: "5px"}} onClick={() => navigate(navigateUrl)}>
                {clickText}
            </a>
        </p>
    );
};


interface MovieInfoProps {
    movie: MovieDetailResponse;
}

export const MovieInfo: React.FC<MovieInfoProps> = ({ movie }) => {
    return (
        <div className={styles.movieInfo}>
            <div className={styles.movieTitle}>
                <h1 className={styles.title}>{movie.title}</h1>
                <div>
                    <button className={styles.ratingBtn}>{movie.rating}</button>
                </div>
            </div>

            <div className={styles.metadata}>
                <div className={styles.metaContainer}>
                    <div className={styles.metaItem}>
                        <CalendarOutlined className={styles.icon}/>
                        <span className={styles.detailFont}>{movie.releaseDate}</span>
                    </div>
                    <div className={styles.divider}/>
                    <div className={styles.metaItem}>
                        <ClockCircleOutlined className={styles.icon}/>
                        <span className={styles.detailFont}>{movie.runningTime} phút</span>
                    </div>
                    <div className={styles.divider}/>
                    <div className={styles.metaItem}>
                        <UserOutlined className={styles.icon}/>
                        <span className={styles.detailFont}>{movie.director}</span>
                    </div>
                </div>
            </div>

            <div className={styles.genre} style={{marginBottom: "0.5rem"}}>
                {movie.genres.map((g, index) => (
                    <span key={index} className={styles.genreTag}>{g}</span>
                ))}
            </div>

            <div className={styles.genre}>
                {movie.actors.map((g, index) => (
                    <span key={index} className={styles.genreTag}>{g}</span>
                ))}
            </div>

            <div className={styles.synopsis}>
                <h3>Nội Dung Phim</h3>
                <p>{movie.description}</p>
            </div>
        </div>
    );
};
