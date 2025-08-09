import { App } from "./App.tsx";
import { createRoot } from "react-dom/client";
import "react-toastify/dist/ReactToastify.css";
import { ToastContainer } from "react-toastify";
import "swiper/css";
import "swiper/css/pagination";

createRoot(document.getElementById("root")!).render(
  <>
    <App />
    <ToastContainer />
  </>
);
