/// <reference types="vite/client" />

import {CLOUDINARY_CLOUD_NAME} from "./config/cloudinaryConfig.ts";

interface ImportMetaEnv {
    readonly VITE_CLOUDINARY_UPLOAD_PRESET: string;
    readonly CLOUDINARY_CLOUD_NAME: string;
}

interface ImportMeta {
    readonly env: ImportMetaEnv;
}
