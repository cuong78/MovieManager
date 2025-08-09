import React, {useState} from 'react';
import styles from "./module-css/AuthPage.module.css"
import UserLayout from "../../layouts/UserLayout/UserLayout.tsx";
import AuthLayout from "../../layouts/AuthLayout/AuthLayout.tsx";
import {useRegister} from "../../hooks/modules/useAuth.ts";
import RadioGroup, {AuthInput} from "../../components/common/Input.tsx";
import {AuthButton} from "../../components/common/Button.tsx";
import {AuthNavigateTitle} from "../../components/common/Text.tsx";

const RegisterPage: React.FC = () => {
    const {formData, setFormData, isLoading, errors, handleRegister} = useRegister();
    const [showPassword, setShowPassword] = useState(false);

    const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
        const {name, value} = e.target;
        setFormData(prev => ({
            ...prev,
            [name]: value
        }));
    };

  return (
    <div className={styles.signupBackground}>
        <UserLayout children={
            <AuthLayout
                mainImage={"https://m.media-amazon.com/images/M/MV5BMzZlMTRkNTEtOWU2MS00NWNlLWE3M2QtMGNlNDc2ZGMyOWYzXkEyXkFqcGc@._V1_FMjpg_UX1000_.jpg"}
                children={
                    <>
                        <form onSubmit={(e) => {
                            e.preventDefault();
                            handleRegister().then();
                        }} className={styles.form}>
                            <div className={styles.formGroup} style={{display: "flex", gap: "20px"}}>
                                <AuthInput
                                    style={{width: "50%"}}
                                    name={"username"}
                                    label={"Username"}
                                    type={"text"}
                                    value={formData.username}
                                    handleChange={handleChange}
                                    error={errors.username}
                                />
                                <AuthInput
                                    style={{width: "50%"}}
                                    name={"fullName"}
                                    label={"Full Name"}
                                    type={"text"}
                                    value={formData.fullName}
                                    handleChange={handleChange}
                                    error={errors.fullName}
                                />
                            </div>
                            <AuthInput
                                name={"email"}
                                label={"Email"}
                                type={"email"}
                                value={formData.email}
                                handleChange={handleChange}
                                error={errors.email}
                            />
                            <div className={styles.formGroup} style={{display: "flex", gap: "20px"}}>
                                <AuthInput
                                    style={{width: "50%"}}
                                    name={"password"}
                                    label={"Password"}
                                    type={showPassword ? 'text' : 'password'}
                                    value={formData.password}
                                    handleChange={handleChange}
                                    error={errors.password}
                                    showPassword={showPassword}
                                    setShowPassword={setShowPassword}
                                />
                                <AuthInput
                                    style={{width: "50%"}}
                                    name={"confirmPassword"}
                                    label={"Confirm Password"}
                                    type={showPassword ? 'text' : 'password'}
                                    value={formData.confirmPassword}
                                    handleChange={handleChange}
                                    error={errors.confirmPassword}
                                    showPassword={showPassword}
                                    setShowPassword={setShowPassword}
                                />
                            </div>
                            <div className={styles.formGroup} style={{display: "flex", gap: "20px"}}>
                                <AuthInput
                                    style={{width: "50%"}}
                                    name={"dateOfBirth"}
                                    label={"Date of Birth"}
                                    type={"date"}
                                    value={formData.dateOfBirth}
                                    handleChange={handleChange}
                                    error={errors.dateOfBirth}
                                />

                                <div style={{width: "50%"}} className={styles.inputWrapper}>
                                    <label className={styles.formLabel}>Gender</label>
                                    <div className={styles.genderOptions}>
                                        <RadioGroup
                                            name={"gender"}
                                            options={[{label:"Male", value:"MALE", id:"male"},
                                                {label:"Female", value:"FEMALE", id:"female"}]}
                                            selectedValue={formData.gender}
                                            onChange={handleChange}
                                        />
                                    </div>

                                </div>
                            </div>
                            <div className={styles.formGroup} style={{display: "flex", gap: "20px"}}>
                                <AuthInput
                                    style={{width: "50%"}}
                                    name={"identityCard"}
                                    label={"Identity Card"}
                                    type={"text"}
                                    value={formData.identityCard}
                                    handleChange={handleChange}
                                    error={errors.identityCard}
                                />
                                <AuthInput
                                    style={{width: "50%"}}
                                    name={"phone"}
                                    label={"Phone"}
                                    type={"tel"}
                                    value={formData.phone}
                                    handleChange={handleChange}
                                    error={errors.phone}
                                />
                            </div>
                            <AuthInput
                                name={"address"}
                                label={"Address"}
                                type={"text"}
                                value={formData.address}
                                handleChange={handleChange}
                                error={errors.address}
                            />
                            <AuthButton isLoading={isLoading} text={"Signup"}/>
                            <AuthNavigateTitle text={"Already have an account?"} navigateUrl={"/login"} clickText={"Login"}/>

                        </form>
                    </>
                }/>
        }/>
    </div>
  );
};

export default RegisterPage;
