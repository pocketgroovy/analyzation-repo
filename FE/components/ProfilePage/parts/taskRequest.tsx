import React, { useEffect, useState } from 'react';
import style from './taskRequest.module.css'
import LocalStorage from '../../../services/localstorage';

const TaskRequest = ({ data, showBenefits }: any) => {
    const onHandleContact = () => {
        LocalStorage.setContactAppointmentCast(`${data?.model?.name} (${data?.model?.profileCode})`);
    };

    const offerClick = () => {
        if (data.isLogin) {
            setTimeout(() => { location.href = "/client/cast-offer?casts=" + data?.model?.profileCode }, 500);
        } else {
            setTimeout(() => { location.href = "/client/login-form" }, 500);
        }
    }
    return (
        <div className={style['pubprof-contact']}>
            <h2 className={style['pubprof-contact__name']}><span>{data.model.name}</span>さんに関するお問い合わせ</h2>
            <div className={style['pubprof-contact__btn-area']}>
                <p className={style['pubprof-contact__btn']}>
                    <a href="/contact/" onClick={onHandleContact}><span>メールでのお問い合わせはこちら</span></a>
                </p>
                <p className={style['pubprof-contact__btn']}>
                    {(!data.role && !data.isAlliance) || (data.isAlliance && data.isAllianceCast && !data.role) ?
                        <a href="javascript:void(0)" onClick={() => { showBenefits(true) }}><span>このキャストにオファーする</span></a> : null}
                    {(!data.isAlliance && data.role) || (data.isAlliance && data.isAllianceCast && data.role) ?
                        <a href="javascript:void(0)" onClick={offerClick}><span>このキャストにオファーする</span></a> : null}
                </p>
            </div>
        </div>
    );
}


export default TaskRequest;