import React from "react";
import {IoMdSearch} from "react-icons/io";
import "../../styles/global.scss";
import styles from "./module-css/Input.module.css";
import {Eye, EyeOff} from "lucide-react";

interface MainSearchBarProps {
    keyword?: string;
    setSearchKeyword?: (kw: string) => void;
}

export const MainSearchBar: React.FC<MainSearchBarProps> = ({ keyword, setSearchKeyword }) => {
    return (
        <div className={"mainSearchBarFrame"}>
            <div className={"mainSearchBar"}>
                <input
                    type="text"
                    placeholder="Enter something..."
                    value={keyword}
                    onChange={(e) => setSearchKeyword?.(e.target.value)}
                />
                <button style={{ paddingTop: "4px" }}>
                    <IoMdSearch />
                </button>
            </div>
        </div>
    );
};


interface AuthInputProps {
    name: string;
    label: string;
    type: string;
    value: string;
    handleChange: (e: React.ChangeEvent<HTMLInputElement>) => void;
    error: string | undefined;
    showPassword?: boolean;
    setShowPassword?: (value: boolean) => void;
    style?: React.CSSProperties;
}

export const AuthInput: React.FC<AuthInputProps> = (
    {name, label, type, value, handleChange, error,
        showPassword, setShowPassword, style}) => {

    return (
        <>
            <div className={"authInputWrapper"} style={style}>
                <label className={"authFormLabel"}>{label}</label>
                <div className={"authInputFrame"}>
                    <input
                        type={type}
                        id={name}
                        name={name}
                        className={"authFormInput"}
                        value={value}
                        onChange={handleChange}
                        placeholder={`${label}`}
                    />
                    <span className={"authInputUnderline"}></span>
                    {setShowPassword && showPassword !== undefined && (
                        <button
                            type="button"
                            className={styles.eyeButton}
                            onClick={() => setShowPassword(!showPassword)}
                        >
                            {showPassword ? <EyeOff size={18} /> : <Eye size={18} />}
                        </button>
                    )}
                </div>
                {error && <span className={styles.error}>{error}</span>}
            </div>
        </>
    );
};

interface MainSearchBarProps {
    onSearch?: (keyword: string) => void;
}

interface RadioGroupProps {
    name: string;
    options: {label: string, value: string, id: string}[];
    selectedValue: string;
    onChange: (e: React.ChangeEvent<HTMLInputElement>) => void;
};

const RadioGroup: React.FC<RadioGroupProps> = ({
                                                   name,
                                                   options,
                                                   selectedValue,
                                                   onChange,
                                               }) => {
    return (
        <>
            {options.map((option) => (
                <div className={styles.radioGroup} key={option.id}>
                    <input
                        type="radio"
                        id={option.id}
                        name={name}
                        value={option.value}
                        checked={selectedValue === option.value}
                        onChange={onChange}
                        className={styles.radioInput}
                    />
                    <label htmlFor={option.id}>{option.label}</label>
                </div>
            ))}
        </>
    );
};

export default RadioGroup;
