import React from "react";
import Navbar from "../../components/common/Navbar.tsx";
import Footer from "../../components/common/Footer.tsx";
import "../../styles/global.scss";

interface UserLayoutProps {
    children: React.ReactNode;
}

const UserLayout: React.FC<UserLayoutProps> = ({ children }) => {

    return (
        <div className={"pageContainer"}>
            <Navbar/>
            {children}
            <Footer/>
        </div>
    );
}

export default UserLayout;