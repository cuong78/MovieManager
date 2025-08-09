import { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuthContext } from '../../context/AuthContext';
import { getRedirectPath, clearRedirectPath } from '../../utils/modules/redirectUtils.ts';
import { LoadingComponent } from '../../components/common/Loading';

const RedirectPage = () => {
  const { user } = useAuthContext();
  const navigate = useNavigate();

  useEffect(() => {
    // Kiểm tra xem có endpoint đã lưu trữ không
    const redirectPath = getRedirectPath();
    
    if (redirectPath) {
      // Xóa endpoint đã lưu trữ và chuyển hướng
      clearRedirectPath();
      navigate(redirectPath);
      return;
    }

    // Nếu không có endpoint đã lưu trữ, chuyển hướng theo role
    if (user?.roles.includes('ROLE_ADMIN')) {
      navigate('/admin/dashboard/revenue-report');
    } else if (user?.roles.includes('ROLE_EMPLOYEE')) {
      navigate('/employee');
    } else {
      navigate('/home');
    }
  }, [user, navigate]);

  return <LoadingComponent type={'Component'} />;
};

export default RedirectPage;