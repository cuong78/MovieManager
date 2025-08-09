import { useEffect } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { apiSendVnpayReturnData } from "../../apis/modules/apiPayment.ts";
import { toast } from "react-toastify";
import { useAuthContext } from "../../context/AuthContext.tsx";
import { LoadingComponent } from "../../components/common/Loading.tsx";
import AutoLayout from "../../layouts/Layout.tsx";

const VnpayReturnPage = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const { user } = useAuthContext();

  useEffect(() => {
    const queryParams = new URLSearchParams(location.search);
    const queryObject: Record<string, string> = {};

    queryParams.forEach((value, key) => {
      queryObject[key] = value;
    });

    apiSendVnpayReturnData(queryObject)
      .then((res: any) => {
        if (res) {
          if (user?.roles.includes("ROLE_EMPLOYEE")) {
            navigate("/employee/booking-result-detail");
          } else {
            navigate("/booking-result-detail");
          }
        } else {
          toast.error("Thanh toán thất bại!");
          navigate("/");
        }
      })
      .catch(() => {
        toast.error("Lỗi hệ thống!");
        navigate("/");
      });
  }, [location.search]);

  return <AutoLayout child={<LoadingComponent type={"Component"} />} />;
};

export default VnpayReturnPage;
