import style from './style/privateAccount.module.css'

const PrivateAccount = () => {
  return (
    <>
        <div className={style['area-pubprof']}>
          <div className={[style['area-pubprof-pc'], style.pc].join(' ')}>
            <div className={style['area-pubprof-main']}>
              <div className={style['area-pubprof-top']}>
                <div className={style['area-undefined']}>
                  <div className={style['lp-prof-undefined']}>
                    <div className={style['lp-prof-undefined__wrap']}>
                      <p className={style['lp-prof-undefined__text']}></p>
                      <p className={style['lp-prof-undefined__catch']}>このアカウントは一般非公開です</p>
                      <p className={style['lp-prof-undefined__catch']}>
                        【
                        <a
                          href="/client/login-form"
                          style={{ color: '#51b8b9', borderBottomWidth: '1px', borderStyle: 'solid' }}
                        >
                          クラウドキャスティングにログイン
                        </a>
                        】してご確認ください
                      </p>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div className={[style['area-pubprof-sp'], style.sp].join(' ')}>
            <div className={style['area-pubprof-top']}>
              <div className={style['area-undefined']}>
                <div className={style['lp-prof-undefined']}>
                  <div className={style['lp-prof-undefined__wrap']}>
                    <p className={style['lp-prof-undefined__text']}></p>
                    <p className={style['lp-prof-undefined__catch']}>このアカウントは一般非公開です</p>
                    <p className={style['lp-prof-undefined__catch']}>
                      【
                      <a
                        href="/client/login-form"
                        style={{ color: '#51b8b9', borderBottomWidth: '1px', borderStyle: 'solid' }}
                      >
                        クラウドキャスティングにログイン
                      </a>
                      】してご確認ください
                    </p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        {/* {!data.isAlliance ? (
          <Footer data={data} castgenreList={castgenreList}></Footer>
        ) : (
          <FooterAlliance footer={data.alliance} />
        )} */}
    </>
  )
}

export default PrivateAccount
