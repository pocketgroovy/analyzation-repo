import style from './support.module.css'

const SupportCreate = () => {
  return (
    <>
      <div className={style['content-container-1']}>
        <span className={style['span-1']}>サポート機能</span>
        <span className={style['span-2']}>サポート機能を知って使って効率の良いオファー作成を</span>
        <span className={style['span-3']}>
          クラウドキャスティングではさまざまなサポート機能をご用意しております。オファー作成にご活用ください。
        </span>
      </div>
      <div className={style['content-container-2']}>
        <div className={style['content-body']}>
          <ul className={style['box-list']}>
            <li className={`${style['box-list-item']} ${style['item-1']}`}>
              <div className={style['item-top']}>
                <a
                  target="_blank"
                  href="https://guide.cloudcasting.jp/howtouse/select/cast-select/#i-5"
                  rel="noreferrer"
                >
                  <div className={style['item-left-1']}></div>
                </a>
                <div className={style['item-right']}>
                  <span className={style['span-1']}>候補者リストの共有</span>
                  <span className={style['span-2']}>
                    多数の応募者をリスト化し、アカウントをお持ちでない方と共有できる機能です。
                    <br />
                    共有者はキャストの詳細を確認し、合格候補の選定を行うことができます。
                    <br />
                    ※パスワードには有効期限がございます。※合格確定はクラウドキャスティングで決済へお進みください。
                  </span>
                </div>
              </div>
              <div className={style['item-bottom']}>
                <a
                  className={style['detail-link']}
                  target="_blank"
                  href="https://guide.cloudcasting.jp/howtouse/select/cast-select/#i-5"
                  rel="noreferrer"
                >
                  詳しくはこちら »
                </a>
              </div>
            </li>
            <li className={style['box-list-item']}>
              <div className={style['item-top']}>
                <a target="_blank" href="https://guide.cloudcasting.jp/howtouse/regist-offer/#i-10" rel="noreferrer">
                  <div className={style['item-left-2']}></div>
                </a>
                <div className={style['item-right']}>
                  <span className={style['span-1']}>オファーテンプレート</span>
                  <span className={style['span-2']}>
                    オファーを作成する際に、SNS投稿や撮影など依頼したい内容別にオファーのテンプレートをご用意しております。「テンプレートを使う」ボタンをクリックすると、内容を反映したオファー作成画面が開きますので、日付やサンプル内容文などを書き換えて申請を行ってください。
                  </span>
                </div>
              </div>
              <div className={style['item-bottom']}>
                  <a
                    className={style['detail-link']}
                    target="_blank"
                    href="https://guide.cloudcasting.jp/howtouse/regist-offer/#i-10"
                    rel="noreferrer"
                  >
                    詳しくはこちら »
                  </a>
              </div>
            </li>
            <li className={style['box-list-item']}>
              <div className={style['item-top']}>
                <a
                  className={style['detail-link']}
                  target="_blank"
                  href="https://guide.cloudcasting.jp/howtouse/select/offer-detail/"
                  rel="noreferrer"
                >
                  <div className={style['item-left-3']}></div>
                </a>
                <div className={style['item-right']}>
                  <span className={style['span-1']}>選考結果発表日延長</span>
                  <span className={style['span-2']}>
                    応募者の中から合格者の選考を「選考結果発表日」までに行っていただきますが、
                    <br />
                    やむを得ず選考日を変更する場合、期限を延長させることができます。延期登録が完了したら応募者に通知が届きます。
                  </span>
                </div>
              </div>
              <div className={style['item-bottom']}>
                <a
                  className={style['detail-link']}
                  target="_blank"
                  href="https://guide.cloudcasting.jp/howtouse/select/offer-detail/"
                  rel="noreferrer"
                >
                  詳しくはこちら »
                </a>
              </div>
            </li>
            <li className={`${style['box-list-item']} ${style['box-list-item-4']}`}>
              <div className={style['item-top']}>
                <a
                  className={style['detail-link']}
                  target="_blank"
                  href="https://guide.cloudcasting.jp/howtouse/search/favorite/"
                  rel="noreferrer"
                >
                  <div className={style['item-left-4']} />
                </a>
                <div className={style['item-right']}>
                  <span className={style['span-1']}>お気に入りリスト</span>
                  <span className={style['span-2']}>
                    募集で集まったキャストや、キャスト検索から気になったキャストは「お気に入りリスト」に登録することができます。
                    <br />
                    お気に入りに登録する事で毎回検索する手間も省け、リストからお気に入りキャストへ一括指名オファーをすることも可能です。
                  </span>
                </div>
              </div>
              <div className={style['item-bottom']}>
                <a
                  className={style['detail-link']}
                  target="_blank"
                  href="https://guide.cloudcasting.jp/howtouse/search/favorite/"
                  rel="noreferrer"
                >
                  詳しくはこちら »
                </a>
              </div>
            </li>
          </ul>
        </div>
      </div>
    </>
  )
}

export default SupportCreate
