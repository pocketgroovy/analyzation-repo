import style from './modalBenefits.module.css';

const login = () => {

}

// @ts-ignore
const ModalBenefitsOfLogin = ({ show, onClose, profileCode }) => {
  const handleCloseClick = (e: any) => {
    e.preventDefault();
    onClose();
  };

  return (
    <div id="login_modal" className={[style['modal'], style[show ? 'open' : 'close']].join(' ')}>
      <div className={style[show ? 'modal-before-login' : 'modal-before-login-out']}>
        <a href="javascript:void(0)" className={style['pubprof-modal__close']} onClick={() => onClose()}>×</a>
        <p className={style['pubprof-modal__catch']}>
        オファーの登録にはログインが必要です
        </p>
        <p className={style['pubprof-modal__text']}>ログインするとさまざまな機能がご利用いただけます。</p>
        <table className={[style["pubprof-modal__contents"], style.pc].join(' ')}>
          <tr className={style["pubprof-modal__contents-tr"]}>
            <td className={style['pubprof-modal__list']}><img src="/images/client/talent/online-research-two-color.png" width="109" height="90" alt="" /></td>
            <td className={style['pubprof-modal__list']}><img src="/images/client/talent/online-report-two-color.png" width="113" height="90" alt="" /></td>
            <td className={style['pubprof-modal__list']}><img src="/images/client/talent/group-55.png" width="112" height="90" alt="" /></td>
            <td className={style['pubprof-modal__list']}><img src="/images/client/talent/notes-two-color.png" width="106" height="90" alt="" /></td>
          </tr>
          <tr className={style["pubprof-modal__contents-tr"]}>
            <td className={[style['pubprof-modal__list'], style['btn'], style['box1']].join(' ')}>より詳しい​検索機能​​</td>
            <td className={[style['pubprof-modal__list'], style['btn']].join(' ')}>限定情報​チェック</td>
            <td className={[style['pubprof-modal__list'], style['btn']].join(' ')}>お気に入りリスト登録​​</td>
            <td className={[style['pubprof-modal__list'], style['btn'], style['box4']].join(' ')}>オファー​登録​​</td>
          </tr>
        </table>
        <table className={[style["pubprof-modal__contents"], style.sp].join(' ')}>
          <tr className={style["pubprof-modal__contents-tr"]}>
            <td className={style['pubprof-modal__list']}><img src="/images/client/talent/online-research-two-color@2x.png" width={109} height={90} /></td>
            <td className={style['pubprof-modal__list']}><img src="/images/client/talent/online-report-two-color@2x.png" width={113} height={90} /></td>
          </tr>
          <tr className={style["pubprof-modal__contents-tr"]}>
            <td className={[style['pubprof-modal__list'], style['pubprof-modal__list-text']].join(' ')}>より詳しい​検索機能​</td>
            <td className={[style['pubprof-modal__list'], style['pubprof-modal__list-text']].join(' ')}>限定情報​チェック</td>
          </tr>
          <tr className={style["pubprof-modal__contents-tr"]} style={{marginTop: '20px'}}>
            <td className={style['pubprof-modal__list']}><img src="/images/client/talent/group-55@2x.png" width={112} height={90} /></td>
            <td className={style['pubprof-modal__list']}><img src="/images/client/talent/notes-two-color@2x.png" width={106} height={90} /></td>
          </tr>
          <tr className={style["pubprof-modal__contents-tr"]}>
            <td className={[style['pubprof-modal__list'], style['pubprof-modal__list-text']].join(' ')}>お気に入りリスト登録​</td>
            <td className={[style['pubprof-modal__list'], style['pubprof-modal__list-text']].join(' ')}>オファー​登録​</td>
          </tr>
        </table>
        <div className={style['pubprof-modal__signup']}>
          <a href='/client/login-form' className={style['pubprof-modal__bnr']}>ログイン</a>
        </div>
      </div>
    </div>
  );
};

export default ModalBenefitsOfLogin;
