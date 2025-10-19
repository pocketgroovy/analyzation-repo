import React, { useEffect, useState } from 'react';
import { useRouter } from 'next/router';
import style from './footer.module.css';
import Link from 'next/link';

const Footer = ({ data, castgenreList }: any) => {
  const [scrollY, setScrollY] = useState(0);
  const [searchValue, setSearchValue] = useState<string>('');
  const router = useRouter();

  useEffect(() => {
    const handleScroll = () => {
      setScrollY(window.scrollY);
    };
    handleScroll();
    window.addEventListener('scroll', handleScroll);
    return () => {
      window.removeEventListener('scroll', handleScroll);
    };
  }, []);

  const scrollToTop = () => {
    window.scrollTo({
      top: 0,
      behavior: 'smooth'
      /* you can also use 'auto' behaviour
         in place of 'smooth' */
    });
  };

  const onHanldeSearchKeyword = () => {
    if (searchValue !== '' && searchValue !== null) {
      router.push(`/client/home/search?keyword=${searchValue}`);
    }
  };

  return (

    <>
      {!data?.agencyCode ? <div>
        <footer className={style['area-footer-publish']}>
          <div className={style['area-footer-publish__inner']}>

            <div className={style['area-footer-publish__content']}>
              <h2 className={style['area-footer-publish__h']}>お探しのキャストは見つかりましたか？</h2>
              <p className={style['area-footer-publish__caption']}>CLOUDCASTINGの登録キャストは多種多様！さまざまな才能を持つキャストが登録しております。</p>
              <div className={style['footersearch']}>
                <input type="text" className={[style['footersearch__input'], style['input_sp']].join(' ')} placeholder="キャスト名・プロフィールコードなど"
                  value={searchValue}
                  onChange={(e) => setSearchValue(e.target.value)} />
                <button className={style['footersearch__btn']} onClick={onHanldeSearchKeyword}><span className={style.pc}>キーワードで検索</span><span className={style.sp}></span></button>
              </div>
              {castgenreList?.length > 0 ? <h3 className={style['footerlv3h']}>キャストジャンル</h3> : null}
              <ul className={style['footertags']}>

                {castgenreList?.map((item: any, index: any) => {
                  return (
                    <Link key={index} href={`/castlist/${item.urlCode}`}>
                      <li key={index} className={style['footertags__item']}>
                        <a target="_blank" rel="noreferrer" href={`/castlist/${item.urlCode}`}>
                          {item.title}
                        </a>
                      </li>
                    </Link>
                  );
                })}

              </ul>
              <h3 className={style['footerlv3h']}>特別メニュー</h3>
              <ul className={style['footertags']}>
                <li className={style['footertags__item']}><a target="_blank" rel="noreferrer" href="/feature/fa">ふるさとアスリート</a></li>
                <li className={style['footertags__item']}><a target="_blank" rel="noreferrer" href="/feature/ynn47">住みます芸人</a></li>
                <li className={style['footertags__item']}><a target="_blank" rel="noreferrer" href="/feature/asobi">ASOBI SYSTEM</a></li>
                <li className={style['footertags__item']}><a target="_blank" rel="noreferrer" href="/feature/vivigirl">ViVigirl</a></li>
                <li className={style['footertags__item']}><a target="_blank" rel="noreferrer" href="/feature/pkgcampaign2018">インフルエンサーキャスティングプラン</a></li>
              </ul>
            </div>

            <div className={[style['area-footer-publish__content'], style['bg_f7f7f7']].join(' ')}>
              <h2 className={style['area-footer-publish__h']}>CLOUDCASTINGご利用ガイド</h2>
              <div className={style['footerguide']}>
                <div className={style['footerguide__col']}>
                  <h3 className={style['footerguide__h']}>オファー作成から実施の流れについて</h3>
                  <img src="/images/client/footer/flow.png" alt="" className={style['footerguide__img']} />
                  <div className={style['footerguide__link']}><a href="https://guide.cloudcasting.jp/howtouse/" target="_blank" rel="noreferrer">詳しい「ご利用の流れ」については、こちら</a></div>
                </div>
                <div className={style['footerguide__col']}>
                  <h3 className={style['footerguide__h']}>お支払い方法</h3>
                  <p className={style['footerguide__text']}>
                    法人の方は、お支払い手続きに「請求書発行（月末締め翌月払い）」と「カード決済」をご利用いただけます。ご希望者に応じて、アカウント情報編集から決済方法を選択してください。<br /><br />

                    カード決済は「VISA/MASTER/JCB/AMEX/Diners」、請求書発行はクライアント様が法人である場合のみ「マネーフォワードケッサイ（後払い）」をご利用いただけます。
                  </p>
                  <img src="/images/client/footerguide2.png" alt="" className={style['footerguide__img']} />
                  <div className={style['footerguide__link']}><a href="https://guide.cloudcasting.jp/howtouse/settlement/" target="_blank" rel="noreferrer">お支払い方法</a></div>
                  <p className={style['footerguide__text']}>
                    カード決済の際、領収書発行が必要な場合は、「決済履歴」に「領収書」発行が可能です。<br /><br />

                    ※ご不明点がある場合はお問い合わせ内容にオファー名、オファーIDを記載いただきお問い合わせください。
                  </p>
                  <div className={style['footerguide__link']}><a href="/contact/" target="_blank" rel="noreferrer">お問い合わせ</a></div>
                </div>
                <div className={style['footerguide__col']}>
                  <h3 className={style['footerguide__h']}>ご利用料金について</h3>
                  <p className={style['footerguide__text']}>
                    <strong>「キャストへの設定報酬額＋システム利用料」</strong>とシンプルな料金形態です。<br /><br />

                    キャストへの報酬はご自由に設定してください。<br />
                    キャストへの報酬支払いはBIJIN&amp;Co.が行うため、支払にかかる煩雑な処理は必要ありません。<br /><br />

                    システム利用料は募集・指名共に報酬額によって変わります。
                  </p>
                  <p className={[style['footerguide__text'], style['frame']].join(' ')}>
                    <strong>＜システム利用料＞</strong><br />
                    ・報酬額が10万円以下の場合は、<br />
                    <strong>1名起用あたり10,000円（税別）</strong><br />
                    ・報酬額が10万円を超える場合は、<br />
                    <strong>1名起用あたり報酬額の10%（税別）</strong>
                  </p>
                  <p className={style['footerguide__text']}>オファーの前に料金シミュレーションもございますので是非ご利用ください。</p>
                  <div className={style['footerguide__link']}><a href="https://guide.cloudcasting.jp/charge/" target="_blank" rel="noreferrer">ご利用料金について</a></div>
                  <div className={style['footerguide__link']}><a href="https://guide.cloudcasting.jp/faq/talent001/" target="_blank" rel="noreferrer">タレント（著名人）・インフルエンサーの相場</a></div>
                </div>
              </div>
              <ul className={style['footerguide_sp']}>
                <li className={style['footerguide_sp__item']}><a href="https://guide.cloudcasting.jp/howtouse/" target="_blank" rel="noreferrer">詳しい「ご利用の流れ」については、こちら</a></li>
                <li className={style['footerguide_sp__item']}><a href="https://guide.cloudcasting.jp/howtouse/settlement/" target="_blank" rel="noreferrer">お支払い方法</a></li>
                <li className={style['footerguide_sp__item']}><a href="/contact/" target="_blank" rel="noreferrer">お問い合わせ</a></li>
                <li className={style['footerguide_sp__item']}><a href="https://guide.cloudcasting.jp/charge/" target="_blank" rel="noreferrer">ご利用料金について</a></li>
                <li className={style['footerguide_sp__item']}><a href="https://guide.cloudcasting.jp/faq/talent001/" target="_blank" rel="noreferrer">タレント（著名人）・インフルエンサーの相場</a></li>
              </ul>
            </div>
            <div className={style['area-footer-publish__content']}>
              <p className={style['footertext']}>
                モデル、タレント、芸能人のキャスティングならCLOUDCASTING（クラウドキャスティング）<br />
                キャストへ仕事依頼や出演依頼が無料で行えます。フリーモデル、インフルエンサー、専門家など、さまざまな分野の才能を持つキャストが登録しています。<br />
                誰もが安心して、才能を発揮できる、才能を見つけ出せる。キャスティングの未来のスタンダード、それが「CLOUDCASTING」です。
              </p>
              <ul className={style['footerregistry']}>
                <li className={[style['footerregistry__item'], style['client']].join(' ')}><a href="/client/public/register">
                  クライアント登録（無料）
                  <span>クライアントとしてお仕事を依頼したい方はこちら</span>
                </a></li>
                <li className={[style['footerregistry__item'], style['cast']].join(' ')}><a href="/cast/public/register" target="_blank" rel="noreferrer">
                  キャスト登録（無料）
                  <span>キャストとしてお仕事を受けたい方はこちら</span>
                </a></li>
              </ul>
            </div>
            <div className={style['area-footer-publish__content2']}>
              <div className={style['footerdata']}>
                <div className={style['footerdata__num']}>現在の登録キャスト数<span>17,649</span>人</div>
                <div className={style['footerdata__brand']}>
                  <img src="/images/client/footer/logo.png" alt="" />
                  <p>クラウドキャスティングはBIJIN&amp;Co.株式会社の登録商標です。</p>
                </div>
              </div>
              <hr className={style['footerhr']} />
              <div className={style['footermenu']}>
                <div className={style['footermenu__col']}>
                  <h3 className={style['footermenu__h']}>サービス</h3>
                  <ul className={style['footermenu__list']}>
                    <li className={style['footermenu__list__item']}><a href="/">HOME</a></li>
                    <li className={style['footermenu__list__item']}><a href="/client/public/register">クライアント新規登録（無料）</a></li>
                    <li className={style['footermenu__list__item']}><a href="/client/login-form">ログイン</a></li>
                    <li className={style['footermenu__list__item']}><a href="/client/public/password-reset">パスワード再設定</a></li>
                    <li className={style['footermenu__list__item']}><a href="/client/home/search">キャスト検索</a></li>
                    <li className={style['footermenu__list__item']}><a href="/castlist/">キャスト特集一覧</a></li>
                    <li className={style['footermenu__list__item']}><a href="/sitemap">サイトマップ</a></li>
                    <li className={style['footermenu__list__item']}>-</li>
                    <li className={style['footermenu__list__item']}><a href="/cast" target="_blank" rel="noreferrer">CLOUDCASTING for CAST</a></li>
                    <li className={style['footermenu__list__item']}><a href="/cast/public/register" target="_blank" rel="noreferrer">キャスト新規登録（無料）</a></li>
                  </ul>
                </div>
                <div className={style['footermenu__col']}>
                  <h3 className={style['footermenu__h']}>規約・運営・その他</h3>
                  <ul className={style['footermenu__list']}>
                    <li className={style['footermenu__list__item']}><a href="https://guide.cloudcasting.jp/terms/" target="_blank" rel="noreferrer">利用規約</a></li>
                    <li className={style['footermenu__list__item']}><a href="https://guide.cloudcasting.jp/ip/" target="_blank" rel="noreferrer">商標・特許</a></li>
                    <li className={style['footermenu__list__item']}><a href="https://www.bijin-co.jp/company/privacypolicy.html" target="_blank" rel="noreferrer">プライバシーポリシー</a></li>
                    <li className={style['footermenu__list__item']}><a href="https://www.bijin-co.jp/company/securitypolicy.html" target="_blank" rel="noreferrer">情報セキュリティポリシー</a></li>
                    <li className={style['footermenu__list__item']}><a href="https://guide.cloudcasting.jp/transaction/" target="_blank" rel="noreferrer">特定商取引法に基づく表示</a></li>
                    <li className={style['footermenu__list__item']}><a href="https://www.bijin-co.jp/company/" target="_blank" rel="noreferrer">企業情報</a></li>
                  </ul>
                </div>
                <div className={style['footermenu__col']}>
                  <a href="https://guide.cloudcasting.jp/" className={style['footermenu__bnr']} target="_blank" rel="noreferrer">ヘルプ・ご利用ガイド</a>
                  <ul className={style['footermenu__list']}>
                    <li className={style['footermenu__list__item']}><a href="https://guide.cloudcasting.jp/requirements/" target="_blank" rel="noreferrer">サービス推奨環境</a></li>
                    <li className={style['footermenu__list__item']}><a href="/contact/" target="_blank" rel="noreferrer">ご要望・お問い合わせメールフォーム</a></li>
                  </ul>
                  <ul className={style['footermenu__sns']}>
                    <li className={[style['footermenu__sns__item'], style['twitter']].join(' ')}><a href="https://twitter.com/cloudcasting_cc" target="_blank" rel="noreferrer"></a></li>
                    <li className={[style['footermenu__sns__item'], style['facebook']].join(' ')}><a href="https://www.facebook.com/bijintokei.japan" target="_blank" rel="noreferrer"></a></li>
                    <li className={[style['footermenu__sns__item'], style['instagram']].join(' ')}><a href="https://www.instagram.com/bijinandco/" target="_blank" rel="noreferrer"></a></li>
                  </ul>
                </div>
              </div>
            </div>
          </div>
          <p className={style['area-footer-publish__cr']}>© BIJIN&amp;Co.</p>
          {scrollY < 100 ? null : <a href="javascript:void(0);" className={style['area-footer-publish__gototop']} onClick={scrollToTop}></a>}
        </footer>
      </div> : null}
    </>
  );
};

export default Footer;
