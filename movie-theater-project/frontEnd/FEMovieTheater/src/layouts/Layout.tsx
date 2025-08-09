import React from "react";
import {useAuthContext} from "../context/AuthContext.tsx";
import EmployeeLayout from "./EmployeeLayout/EmployeeLayout.tsx";
import UserLayout from "./UserLayout/UserLayout.tsx";
import AdminLayout from "./AdminLayout/AdminLayout.tsx";

interface AutoLayoutProps {
    child: React.ReactNode;
}

const AutoLayout: React.FC<AutoLayoutProps> = ({child}) => {
    const {user} = useAuthContext();

    return (
        <>
            {user?.roles.includes('ROLE_ADMIN') ? (
                <>
                    <AdminLayout children={child}/>
                </>
            ) : user?.roles.includes('ROLE_EMPLOYEE') ? (
                <>
                    <EmployeeLayout children={child}/>
                </>
            ) : (
                <>
                    <UserLayout children={child}/>
                </>
            )}
        </>
    );
}

export default AutoLayout;