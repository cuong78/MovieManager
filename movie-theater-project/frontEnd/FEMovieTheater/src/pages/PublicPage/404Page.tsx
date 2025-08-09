import React from "react";
import UserLayout from "../../layouts/UserLayout/UserLayout.tsx";
import {BasicButton} from "../../components/common/Button.tsx";
import {DocumentTitle} from "../../components/common/Text.tsx";

const NotFoundPage: React.FC = () => {
    return (
        <>
            <UserLayout children={
                <>
                    <div style={{width: "100%", justifyItems: "center", display: "grid"}}>
                        <DocumentTitle text={"Ooops! Sorry, we can't find that page"}/>
                        <img
                            src={"https://res.cloudinary.com/dchh42alp/image/upload/v1749541313/qdtior3rvf12nwb5cvzd.jpg"}
                            alt={"404"}
                            style={{width: "45%", objectFit: "fill"}}
                        />
                        <BasicButton text={"Back To HomePage"} navigateLink={"/home"}/>
                    </div>
                </>
            }/>
        </>
    );
};

export default NotFoundPage;