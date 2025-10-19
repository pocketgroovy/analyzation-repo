import { Fragment } from 'react'
import style from './mobileStyle.module.css'

const MemberBoxMobile = ({ castList }: any) => {
  return (
    <>
      <div className={style['member-box']}>
        <a href="/castlist/hokkaidofreaks" target="_blank" rel="noreferrer">
          <div className={style['member-text']}>
            <div className={style['member-link']}>MEMBER</div>
          </div>
        </a>
        <div className={style['member-box-bottom']}>
          <div className={style['profile-box']}>
            {castList?.map((cast: any, index: number) => {
              return (
                <Fragment key={index}>
                  <a href={`/profile/${cast.profileCode}`} className={style['profile-card-link']}>
                    <div className={style['profile-card']}>
                      <div className={style['profile-image-container']}>
                        <div
                          className={style['profile-image']}
                          style={{ background: `url(${cast.bmsImageHash1}) no-repeat center` }}
                        ></div>
                      </div>
                      <div className={style['profile-name']}>
                        <span className={style['profile-name-text']}>{cast.name}</span>
                      </div>
                      <div className={style['profile-note']}>{cast.catchCopy}</div>
                    </div>
                  </a>
                </Fragment>
              )
            })}
          </div>
        </div>
      </div>
    </>
  )
}

export default MemberBoxMobile
