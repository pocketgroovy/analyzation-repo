import style from './style.module.css';
const CastFooter = () => {
  return (
    <>
      <div className={style["global-footer"]}>
        <div className={style["global-footer__inner"]}>
          <div className={style["global-footer__row"]}>
            <div className={style["global-footer__logo"]}>
              <img src="/images/client/logo_gray_243x24.png" alt="クラウドキャスティング" />
            </div>
            <div className={style["global-footer__links"]}>
              <a target='_blank' href="/contact/">
                ご要望・お問い合わせはこちら
              </a>
              <a target='_blank' rel="noreferrer" href="https://guide.cloudcasting.jp/requirements/">
                サービス推奨環境はこちら
              </a>
            </div>
          </div>

          <div className={style["global-footer__row"]}>
            <ul className={style["global-footer__list"]}>
              <li className={style["global-footer__list__item"]}>
                <a target='_blank' href="/castlist/newcast">
                  注目の新規キャスト
                </a>
              </li>
              <li className={style["global-footer__list__item"]}>
                <a target='_blank' href="/castlist/instagramers">
                  インスタグラマー
                </a>
              </li>
              <li className={style["global-footer__list__item"]}>
                <a target='_blank' href="/castlist/worlds">
                  外国人モデル・ハーフモデル
                </a>
              </li>
              <li className={style["global-footer__list__item"]}>
                <a target='_blank' href="/castlist/mamasmodel">
                  ママモデル
                </a>
              </li>
              <li className={style["global-footer__list__item"]}>
                <a target='_blank' href="/castlist/mensmodel">
                  男性モデル・イケメンモデル
                </a>
              </li>
              <li className={style["global-footer__list__item"]}>
                <a target='_blank' href="/castlist/writers">
                  ライター・エディター
                </a>
              </li>
              <li className={style["global-footer__list__item"]}>
                <a target='_blank' href="/castlist/teenkidsbaby">
                  ティーンモデル
                </a>
              </li>
              <li className={style["global-footer__list__item"]}>
                <a target='_blank' href="/castlist/mrsmodel">
                  ミセスモデル
                </a>
              </li>
              <li className={style["global-footer__list__item"]}>
                <a target='_blank' href="/castlist/masterofceremonies">
                  MC・司会
                </a>
              </li>
              <li className={style["global-footer__list__item"]}>
                <a target='_blank' href="/castlist/narrator">
                  声優・ナレーター
                </a>
              </li>
              <li className={style["global-footer__list__item"]}>
                <a target='_blank' href="/castlist/campaigngirl">
                  キャンペーンガール・レースクイーン
                </a>
              </li>
              <li className={style["global-footer__list__item"]}>
                <a target='_blank' href="/feature/fa">
                  ふるさとアスリート
                </a>
              </li>
              <li className={style["global-footer__list__item"]}>
                <a target='_blank' href="/feature/ynn47">
                  住みます芸人
                </a>
              </li>
              <li className={style["global-footer__list__item"]}>
                <a target='_blank' href="/feature/asobi">
                  ASOBI SYSTEM
                </a>
              </li>
              <li className={style["global-footer__list__item"]}>
                <a target='_blank' href="/feature/avex">
                  avex management
                </a>
              </li>
              <li className={style["global-footer__list__item"]}>
                <a target='_blank' href="/feature/vivigirl">
                  ViVigirl
                </a>
              </li>
              <li className={style["global-footer__list__item"]}>
                <a target='_blank' href="/castlist/yX1L">
                  ワタナベエンターテインメント
                </a>
              </li>
              <li className={style["global-footer__list__item"]}>
                <a target='_blank' href="/castlist/lxrI">
                  吉田正樹事務所
                </a>
              </li>
              <li className={style["global-footer__list__item"]}>
                <a target='_blank' href="/castlist/VT0U">
                  Muse party
                </a>
              </li>
            </ul>

            <div className={style["global-footer__manual"]}>
              <a target='_blank' rel="noreferrer" href="https://guide.cloudcasting.jp">
                <img src="/images/client/bnr2.png" alt="マニュアルサイト" />
              </a>
            </div>
          </div>
        </div>
      </div>
      <div className={style["global-copyright"]}>
        <div className={style["global-copyright__inner"]}>
          <ul className={style["global-copyright__list"]}>
            <li className={style["global-copyright__list__item"]}>
              <a target='_blank' href="/contact/">
                お問い合わせ
              </a>
            </li>
            <li className={style["global-copyright__list__item"]}>
              <a target='_blank' rel="noreferrer" href="https://guide.cloudcasting.jp/terms/">
                利用規約
              </a>
            </li>
            <li className={style["global-copyright__list__item"]}>
              <a target='_blank' rel="noreferrer" href="https://guide.cloudcasting.jp/ip/">
                商標・特許
              </a>
            </li>
            <li className={style["global-copyright__list__item"]}>
              <a target='_blank' rel="noreferrer" href="https://www.bijin-co.jp/company/privacypolicy.html">
                プライバシーポリシー
              </a>
            </li>
            <li className={style["global-copyright__list__item"]}>
              <a target='_blank' rel="noreferrer" href="https://www.bijin-co.jp/company/securitypolicy.html">
                情報セキュリティポリシー
              </a>
            </li>
            <li className={style["global-copyright__list__item"]}>
              <a target='_blank' rel="noreferrer" href="https://guide.cloudcasting.jp/external_service/">
                外部送信規律に関する公表事項
              </a>
            </li>
            <li className={style["global-copyright__list__item"]}>
              <a target='_blank' rel="noreferrer" href="https://guide.cloudcasting.jp/transaction/">
                特定商取引法に基づく表示
              </a>
            </li>
            <li className={style["global-copyright__list__item"]}>
              <a target='_blank' rel="noreferrer" href="http://www.bijin-co.jp/">
                企業情報
              </a>
            </li>
          </ul>
          <span className={style["global-copyright__text"]}>© BIJIN&amp;Co.</span>
        </div>
      </div>
    </>
  );
};

export default CastFooter;
