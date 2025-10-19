import React from 'react';
import maincss from './main.module.css';
import { formtSilderImageUrl } from '../../../../utils/formats';


const Main = ({ agent, castList }: { agent: any; castList: any; }) => {

  function About() {
    if ((agent.aboutLede != null && agent.aboutLede != '') || agent.aboutImg1 != null || agent.aboutImg2 != null) {
      return <div id="about-link" className={maincss['agency-about']}>
	           {agent.aboutLede && <p className={maincss['agency-about__text']} dangerouslySetInnerHTML={{ __html: agent.aboutLede.replaceAll('\n', '</br>') }}></p>}
	           <div className={maincss['agency-about__pic-area']}>
		         {agent.aboutImg1 && <div className={[maincss['agency-about__pic'], (agent.aboutImg1 != null && agent.aboutImg2 != null) ? maincss['agency-about__pic--half'] : maincss['agency-about__pic--full'] ].join(' ')}><img src={`/uploaded/castlist/${agent.code}/${agent.aboutImg1}`} alt="" /></div>}
		         {agent.aboutImg2 && <div className={[maincss['agency-about__pic'], (agent.aboutImg1 != null && agent.aboutImg2 != null) ? maincss['agency-about__pic--half'] : maincss['agency-about__pic--full'] ].join(' ')}><img src={`/uploaded/castlist/${agent.code}/${agent.aboutImg2}`} alt="" /></div>}
	           </div>
    	     </div>
    } else {
      return null
    }
  }

  return (

    <div>
      <head>
		<meta name="viewport" content="width=device-width, initial-scale=1" />
      </head>
      <body className={maincss['logouttop-body--login60']} id='top'>

    	<div className={maincss['agency-mv']} style={{ backgroundImage: agent.backgroundImg ? `url(/uploaded/castlist/${agent.code}/${agent.backgroundImg})` : "" }}>
		  <p className={maincss['agency-mv__logo']} style={{ backgroundImage: agent.logoImg ? `url(/uploaded/castlist/${agent.code}/${agent.logoImg})` : "" }}></p>
		  <p className={maincss['agency-mv__h']} style={{ whiteSpace: 'break-spaces' }}>{agent.catchPhrase}</p>
		  <p className={maincss['agency-mv__btn']}><a href={`/client/public/register/agency/form?code=${agent.code}`}>新規登録（無料）</a></p>
		</div>

        <About />

   	    <div id="resolve-link" className={maincss['agency-resolve']}>
		  <p className={maincss['agency-resolve__h']}>クラウドキャスティングなら<br />カンタン、スムーズにオファーできる</p>
		  <p className={maincss['agency-resolve__text']}>タレントやモデルをキャスティングする場合の困りごと、<br />クラウドキャスティングですべて解決できます。</p>
		  <ul className={maincss['agency-resolve__list']}>
		    <li className={maincss['agency-resolve__item']}>
			  <p className={maincss['agency-resolve__item__top']}>適正価格で<br />キャスティング</p>
			  <p className={[maincss['agency-resolve__item__pic'], maincss['agency-resolve__item__pic--01']].join(' ')}></p>
			  <p className={maincss['agency-resolve__item__text']}>キャストに支払う報酬は自由設定。手数料は契約が成立した場合に発生する「システム利用料 1人あたり1万円〜」のみ（※）でキャスティングをすることができます。
			  	<span>※事務局がオファーを代行する場合はディレクション費が発生します。</span></p>
			</li>
			<li className={maincss['agency-resolve__item']}>
			  <p className={maincss['agency-resolve__item__top']}>さまざな条件で<br />候補者を探す</p>
			  <p className={[maincss['agency-resolve__item__pic'], maincss['agency-resolve__item__pic--02']].join(' ')}></p>
			  <p className={maincss['agency-resolve__item__text']}>登録しているキャストのプロフィールの「キーワード」や「年齢」「身長」「フォロワー数」「在住都道府県」「評価」などさまざまな切り口で、起用したいキャストを探すことができます。</p>
			</li>
			<li className={maincss['agency-resolve__item']}>
			  <p className={maincss['agency-resolve__item__top']}>多くの<br />候補者から選ぶ</p>
			  <p className={[maincss['agency-resolve__item__pic'], maincss['agency-resolve__item__pic--03']].join(' ')}></p>
			  <p className={maincss['agency-resolve__item__text']}>内容や出演日、報酬などの条件を定めたオファーを作成し参加者を募ることで、多数の応募者の中から起用するキャストを選ぶことができます。</p>
			</li>
			<li className={maincss['agency-resolve__item']}>
			  <p className={maincss['agency-resolve__item__top']}>個別に<br />出演交渉する</p>
			  <p className={[maincss['agency-resolve__item__pic'], maincss['agency-resolve__item__pic--04']].join(' ')}></p>
			  <p className={maincss['agency-resolve__item__text']}>条件に合うキャストが見つかったら、キャストを指名しオファーすることで、個別に条件を設定して出演交渉を行うことができます。</p>
			</li>
			<li className={maincss['agency-resolve__item']}>
			  <p className={maincss['agency-resolve__item__top']}>契約業務を<br />軽減する</p>
			  <p className={[maincss['agency-resolve__item__pic'], maincss['agency-resolve__item__pic--05']].join(' ')}></p>
			  <p className={maincss['agency-resolve__item__text']}>クラウドキャスティング上でオファー、キャスト合意することで契約締結が完了。オファーするキャストが個人事業主であっても特別な処理は必要ありません。</p>
			</li>
		  </ul>
		</div>
		<div className={maincss['agency-register']}>
		  <p className={maincss['agency-register__h']}>メール・ご担当者名などを入力するだけ！今すぐご登録ください</p>
		  <p className={maincss['agency-register__btn']}><a href={`/client/public/register/agency/form?code=${agent.code}`}>新規登録（無料）</a></p>
		  <p className={maincss['agency-register__link']}><a href="/client/login-form">すでに登録済みの場合はこちらよりログイン</a></p>
		  <p className={maincss['agency-register__link']}><a href="/cast/" target="_blank" rel="noreferrer">キャストとして依頼を受けたい方はこちら</a></p>
		</div>

		<div id="cast-link" className={maincss['agency-cast']}>
    	  <p className={maincss['agency-cast__h']}>30,000名<span>※</span>を超えるキャストの中から探せる</p>
		  <p className={maincss['agency-cast__notes']}>※プロフィール公開/非公開の登録者合計</p>
		  <p className={maincss['agency-cast__text']}>タレント、専門家、フリーランス、インフルエンサーなど、<br />さまざまな角度からイメージにあうキャストを検索。<br />イメージあったキャストが見つかります。</p>
		  <div className={maincss['agency-cast__icon']}><img src="/images/client/agency/icon_cast.svg" width="280" height="180" alt="" /></div>
          <ul className={maincss['agency-cast__list']}>
		    {castList?.map((item: any, index: any) => {
			  return (
			    <li key={index} className={maincss['agency-cast__cast-info']} >
				  <div className={maincss['agency-cast__cast-info__img']}><div className={maincss['agency-cast__cast-info__img-bg']} style={{ backgroundImage: item.bmsImageHash1 ? `url('${formtSilderImageUrl(item.bmsImageHash1)}')` : "" }} ><a href={`/profile/${item.profileCode}`}></a></div></div>
				    <p className={[maincss['agency-cast__cast-info__name'], maincss['pc']].join(' ')}>{item.name}</p>
				    <p className={[maincss['agency-cast__cast-info__catch'], maincss['pc']].join(' ')}>{item.catchCopy}</p>
				</li>
			  );
            })}
		   </ul>
        </div>

		<div id="price-link" className={maincss['agency-price']}>
          <p className={maincss['agency-price__h']}>ご利用料金</p>
          <p className={maincss['agency-price__text']}>アカウント登録・オファー登録は無料、料金はオファー<span>成立時のみ発生</span>。<br />まずは、ご予算に合わせたオファーを作成ください。</p>
            <div className={maincss['agency-price__pic']}>
	          <img src="/images/client/agency/price_pc.png" width="1200" height="180" className={maincss['pc']} alt="システム利用料報酬が10万円以下なら一律1万円or報酬が10万円以上なら報酬の10% + キャスト報酬が自由指定" />
			  <img src="/images/client/agency/price_sp.png" width="470" height="330" className={maincss['sp']} alt="システム利用料報酬が10万円以下なら一律1万円or報酬が10万円以上なら報酬の10% + キャスト報酬が自由指定" />
			</div>
			<table className={maincss['agency-price__table']}>
			  <tr>
			    <th className={maincss['agency-price__table__h']} colSpan={2}>利用例 : 報酬が10万円以下の場合</th>
			  </tr>
			  <tr>
			    <td className={maincss['agency-price__table__gray']}>10万円の報酬で1名のオファーが成立した場合</td>
			    <td className={maincss['agency-price__table__white']}>（システム利用料1万円 ＋ 5万円）✕ 1名 = 6万円（税別）</td>
			  </tr>
			</table>
			<table className={maincss['agency-price__table']}>
			  <tr>
			    <th className={maincss['agency-price__table__h']} colSpan={2}>利用例 : 報酬が10万円以上の場合</th>
			  </tr>
			  <tr>
			    <td className={maincss['agency-price__table__gray']}>50万円の報酬で1名のオファーが成立した場合</td>
			    <td className={maincss['agency-price__table__white']}>（システム利用料5万円 ＋ 50万円）✕ 1名 = 55万円（税別）</td>
			  </tr>
			</table>
			<div className={maincss['agency-price__notes']}>
			  <p className={maincss['agency-price__notes__h']}>＜ご留意事項＞</p>
			  <p className={maincss['agency-price__notes__text']}>・　オファーは全て事務局による審査承認制です。実施内容が不明瞭な場合、承認・公開されない場合がございますのでご注意ください。</p>
			  <p className={maincss['agency-price__notes__text']}>・　オファーは必ず成立するとは限りません。依頼した本人の活動状況や実施内容の趣旨によって、依頼をお受けできないこともございますのでご注意ください。</p>
			  <p className={maincss['agency-price__notes__text']}>・　本サービスでは、決済前の原則本サービス外でのやりとりを禁止とさせて頂いております。利用規約をご精読の上、ご利用ください。</p>
			</div>
		</div>
		<div className={maincss['agency-support']}>
	      <p className={maincss['agency-support__h']}>充実サポートで困った時も安心</p>
	      <p className={maincss['agency-support__text']}>マニュアルやFAQに加えて、メールでのお問い合わせも可能です。<br />お困りの際は、いつでもサポートいたします。</p>
		  <div className={maincss['agency-support__pic']}><img src="/images/client/agency/icon_support.svg" width="198" height="140" /></div>
		  <div className={maincss['agency-support__btn']}><a href="/contact/">お問い合わせ</a></div>					
        </div>
        <div className={maincss['agency-function']}>
          <p className={maincss['agency-function__h']}>便利な機能</p>
          <p className={maincss['agency-function__text']}>クラウドキャスティングのさまざまな機能ご紹介します。</p>
          <ul className={maincss['agency-function__contents']}>
            <li className={maincss['agency-function__list']}>
              <p className={maincss['agency-function__list__h']}>エントリー情報を動画でチェック</p>
              <div className={maincss['agency-function__list__pic']}><img src="/images/client/agency/feature_1.png" width="360" height="240" /></div>
              <p className={maincss['agency-function__list__text']}>公開されているプロフィールと実際のイメージが違ったなどを減らすために、キャストに動画をアップしてエントリーをしてもらうことができます。表情やポージングの動きを確認したり、簡単なセリフから声を確認するなど、オンラインでの選考をより精度高く行っていただくことができます。</p>
            </li>
            <li className={maincss['agency-function__list']}>
              <p className={maincss['agency-function__list__h']}>候補者リストを自動生成</p>
              <div className={maincss['agency-function__list__pic']}><img src="/images/client/agency/feature_2.png" width="360" height="240" /></div>
              <p className={maincss['agency-function__list__text']}>クラウドキャスティングで指名、または募った候補者のリストを生成し、アカウントを持っていない方にも簡単に共有することができます。<br />候補者リストでは、応募者のエントリー情報の確認（※）や選考のメモなどを行うことができ、関係者間での選考作業を簡単に行うことができます。<br /><span>※エントリー情報は募集オファー作成時のみご確認いただけます。</span></p>
            </li>
            <li className={maincss['agency-function__list']}>
              <p className={maincss['agency-function__list__h']}>プロダクションからの提案を受ける</p>
              <div className={maincss['agency-function__list__pic']}><img src="/images/client/agency/feature_3.png" width="360" height="240" /></div>
              <p className={maincss['agency-function__list__text']}>クラウドキャスティング上で募集を行った場合、規定の条件に合致しない場合も、プロダクションから参加できる条件が提示されることがあります。提案されたキャストと条件を確認の上、追加オファーを行うことができます。</p>
            </li>
          </ul>
        </div>
		<div className={maincss['agency-achievement']}>
		  <div className={maincss['agency-achievement__inner']}>
		    <p className={maincss['agency-achievement__h']}>CUSTOMERS</p>
		    <p className={maincss['agency-achievement__h-bottom']}>導入企業例</p>
		    <p className={maincss['agency-achievement__title']}><span>CLIENT</span></p>
		    <p className={[maincss['agency-achievement__img'], maincss['pc']].join(' ')}><img src="/images/logouttop/logo_client_group.png" width="1046" height="126" /></p>
		    <p className={[maincss['agency-achievement__img'], maincss['sp']].join(' ')}><img src="/images/logouttop/logo_client_group_SP.png" width="412" height="182" /></p>
		    <p className={maincss['agency-achievement__title']}><span>PRODUCTION</span></p>
		    <p className={[maincss['agency-achievement__img'], maincss['pc']].join(' ')}><img src="/images/logouttop/logo_production_group.png" width="931" height="146" /></p>
		    <p className={[maincss['agency-achievement__img'], maincss['sp']].join(' ')}><img src="/images/logouttop/logo_production_group_SP.png" width="407" height="135" /></p>
		  </div>			
        </div>

		<div className={maincss['agency-register']}>
		  <p className={maincss['agency-register__h']}>メール・ご担当者名などを入力するだけ！今すぐご登録ください</p>
		  <p className={maincss['agency-register__btn']}><a href={`/client/public/register/agency/form?code=${agent.code}`}>新規登録（無料）</a></p>
		  <p className={maincss['agency-register__link']}><a href="/client/login-form">すでに登録済みの場合はこちらよりログイン</a></p>
		  <p className={maincss['agency-register__link']}><a href="/cast/" target="_blank" rel="noreferrer">キャストとして依頼を受けたい方はこちら</a></p>
        </div>

		<div className={maincss['notes-box']}>
		  <h2 className={maincss['notes-box__h']}>【ご注意ください】自動的に迷惑メールやゴミ箱に振り分けられてしまう可能性がございます。</h2>
		  <p className={maincss['notes-box__text']}>
		  『@cloudcasting.jp』のアドレスからのメールを受信できるように設定をお願い致します。<br /><br />入力内容の確認・登録後、ご登録いただいたアドレス宛に認証用のメールをお送り致します。フリーメールをご利用の場合、またはそれに限らず、お送りさせていただく認証メールが「迷惑メール」や「なりすましメール」として処理される場合がございます。認証メール送信後、時間が経ってもメールを受信いただけない場合は一度「迷惑メールフォルダ」か「削除済みフォルダ」をご確認頂けますようお願い致します。
		  </p>
        </div>

	  </body>
    </div>
  );
};

export default Main;
