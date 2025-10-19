import React from 'react'
import style from './style.module.css'

const StepReport = () => {
  return (
      <>
          <div className={style['container']}>
              <img className={style['pc']} src='/images/client/step@2x.png' />
              <img className={style['sp']} src='/images/client/step.png' />
          </div>
          <div className={style['container2']} >
              <a className={style['guide']} href="https://cast-guide.cloudcasting.jp/offer/report/" target="_blank">レポート機能の使い方はこちら</a>
          </div>
      </>
  )
}

export default StepReport
