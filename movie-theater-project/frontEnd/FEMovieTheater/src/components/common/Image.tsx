import React from "react";

interface informationProps {
    imgUrl: string;
    imgLabel: string;
}

export const IntroductionImage: React.FC<informationProps> = ( {imgUrl, imgLabel} ) => {

    return (
        <>
            <div className={"introductionImageFrame"}>
                <img
                    src={imgUrl}
                    alt="MovieList Banner"
                    className={"introductionImage"}
                />
                <div className={"introductionImageLabel"}>
                    <a>
                        {imgLabel}
                    </a>
                </div>
            </div>
        </>
    );
};

