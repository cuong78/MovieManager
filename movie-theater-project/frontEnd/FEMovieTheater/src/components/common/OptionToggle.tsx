import React from "react";
import styles from "./module-css/OptionToggle.module.css";
import {Tabs, TabsProps} from "antd";

interface MovieTypeOption {
    value: 'UpComing' | 'ComingSoon',
    setValue: (value: 'UpComing' | 'ComingSoon') => void
    label1: string;
    label2: string;
}

export const SelectMovieType: React.FC<MovieTypeOption> = ({value, setValue, label1, label2}) => {

    const items: TabsProps['items'] = [
        {
            key: '1',
            label: label1,
        },
        {
            key: '2',
            label: label2,
        },
    ];

    const handleChange = (key: string) => {
        if (key === "1") {
            setValue('UpComing');
        }else {
            setValue('ComingSoon');
        }
    };

    return (
        <>
            <div className={`${styles.wrapper} unSelect`}>
                <Tabs
                    activeKey={value === 'UpComing' ? "1" : "2"}
                    onChange={handleChange}
                    items={items}
                    className={styles.tabs}
                    tabBarGutter={32}
                />
            </div>
        </>
    );
};


interface NewsTypeOption {
    value: 'Blog' | 'News',
    setValue: (value: 'Blog' | 'News') => void
    label1: string;
    label2: string;
}

export const SelectNewsType: React.FC<NewsTypeOption> = ({value, setValue, label1, label2}) => {

    const items: TabsProps['items'] = [
        {
            key: '1',
            label: label1,
        },
        {
            key: '2',
            label: label2,
        },
    ];

    const handleChange = (key: string) => {
        if (key === "1") {
            setValue('Blog');
        }else {
            setValue('News');
        }
    };

    return (
        <>
            <div className={`${styles.wrapper} unSelect`}>
                <Tabs
                    activeKey={value==='Blog' ? "1" : "2"}
                    onChange={handleChange}
                    items={items}
                    className={styles.tabs}
                    tabBarGutter={32}
                />
            </div>
        </>
    );
};
