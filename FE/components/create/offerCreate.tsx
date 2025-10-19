import style from './offer.module.css'
import Image from 'next/image'
import Link from 'next/link'

const OfferCreate = () => {
  return (
    <>
      <div className={style['content-container-1']}>
        <div className={`${style['content-top']} ${style['content-top-job']}`}>
          <div className={style['content-top-1']}>
            <Image
              src="/images/client/create/img-cast-offer-00@3x.png"
              alt="クラウドキャスティング"
              width="112"
              height="130"
              objectFit="contain"
            />
          </div>
          <div className={`${style['content-top-2']} ${style['content-top-2-job']}`}>
            <span className={style['span-1']}>指名オファー</span>
            <span className={style['span-2-job']}>条件に合うキャストに指名できるオファーです</span>
            <span className={style['span-3']}>
              登録キャストの中からピンポイントで指定のキャストにオファーを送ることができるオファーです。
              <br />
              イメージに合致するキャストを厳選したい場合などにご活用ください。
            </span>
          </div>
          <div className={style['content-top-3']}>
            <div className={style['top-3-content']}>
              <div>
                <Image
                  src="/images/client/create/lv-1-icon-chack-3-copy-2@3x.png"
                  alt="クラウドキャスティング"
                  width="16"
                  height="11"
                />
                <span className={style['span-1']}>写真からイメージに合う人をこだわって探す</span>
              </div>
              <div>
                <Image
                  src="/images/client/create/lv-1-icon-chack-3-copy-2@3x.png"
                  alt="クラウドキャスティング"
                  width="16"
                  height="11"
                />
                <span className={style['span-1']}>企画合致する「◯◯な才能を持った人」を探す</span>
              </div>
              <div>
                <Image
                  src="/images/client/create/lv-1-icon-chack-3-copy-2@3x.png"
                  alt="クラウドキャスティング"
                  width="16"
                  height="11"
                />
                <span className={style['span-1']}>知名度があるタレント・専門家に出演交渉する</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      <div className={style['content-container-2']}>
        <ul className={style['box-list']}>
          <li className={style['box-list-item']}>
            <div className={style['item-left']}>
              <span className={style['span-1']}>STEP.1</span>
              <span className={style['span-2']}>条件に合うキャストを探す</span>
              <span className={style['span-3']}>
                キャスト検索からイメージに合うキャストを探してください。条件を追加して並び替えや絞り込みをすることもできます。
                <br />
                キャストへ「仕事を依頼する」ボタンをクリックすると、オファー登録に進みます。
              </span>
            </div>
            <div className={style['item-right']}>
              <div className={style['item-button']}>
                <Link href="https://guide.cloudcasting.jp/howtouse/search/">
                  <a className={style['item-button-1']} target="_blank">
                    キャストを探す
                  </a>
                </Link>
                <Link href="https://guide.cloudcasting.jp/howtouse/select/cast-select/#i-5">
                  <a className={style['item-button-2']} target="_blank">
                    候補者リスト作成
                  </a>
                </Link>
              </div>
              <div className={style['item-image-1']}></div>
            </div>
          </li>
          <li className={style['box-list-item']}>
            <div className={style['item-left']}>
              <span className={style['step-2']}>STEP.2</span>
              <span className={style['span-2']}>オファー登録・申請する</span>
              <span className={style['span-3']}>
                ご希望の日程・金額・参加条件等を記載し、申請してください。
                <br />
                オファー内容を事務局が確認し承認するとキャストに通知が届きます。
              </span>
            </div>
            <div className={style['item-right']}>
              <div className={style['item-button']}>
                <Link href="https://guide.cloudcasting.jp/howtouse/regist-offer/#i-14">
                  <a className={style['item-button-1']} target="_blank">
                    オファーサンプル
                  </a>
                </Link>
                <Link href="https://guide.cloudcasting.jp/howtouse/regist-offer/#i-10">
                  <a className={style['item-button-2']} target="_blank">
                    テンプレート活用方法
                  </a>
                </Link>
              </div>
              <div className={style['item-image-2']}></div>
            </div>
          </li>
          <li className={style['box-list-item']}>
            <div className={style['item-left']}>
              <span className={style['step-2']}>STEP.3</span>
              <span className={style['span-2']}>決済してキャスティング成立！</span>
              <span className={style['span-2']}>メッセージで詳細確認する</span>
              <span className={style['span-3']}>
                オファーを了承したキャストに対して合否判定を行った上で、決済を行ってください。
                <br />
                決済後、当日に向けて細かなやりとりなどメッセージで打ち合せを行ってください。
              </span>
            </div>
            <div className={style['item-right']}>
              <div className={style['item-button']}>
                <Link href="https://guide.cloudcasting.jp/howtouse/settlement/">
                  <a className={style['item-button-1']} target="_blank">
                    決済について
                  </a>
                </Link>
                <Link href="https://guide.cloudcasting.jp/howtouse/offer_correspondence/cast_correspondence/">
                  <a className={style['item-button-2']} target="_blank">
                    決済後終了まで
                  </a>
                </Link>
              </div>
              <div className={style['item-image-3']}></div>
            </div>
          </li>
          <li className={`${style['box-list-item']} ${style['box-list-item-4']}`}>
            <div className={style['item-left']}>
              <span className={style['span-1']}>STEP.4</span>
              <span className={style['span-2']}>キャスト評価を付ける</span>
              <span className={style['span-3']}>
                出演終了後、キャストへの評価を入力するとすべての工程が完了します。
              </span>
            </div>
            <div className={style['item-right']}>
              <div className={style['item-image-4']}></div>
            </div>
          </li>
        </ul>
      </div>
      <div className={style['content-container-3']}>
        <Link href="/client/cast/search">
          <a className={style['item-button-text']}>指名オファー作成</a>
        </Link>
      </div>
    </>
  )
}

export default OfferCreate
