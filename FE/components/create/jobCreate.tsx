import style from './offer.module.css'
import Image from 'next/image'
import Link from 'next/link'

const JobCreate = () => {
  return (
    <>
      <div className={style['content-container-1']}>
        <div className={style['content-top']}>
          <div className={style['content-top-1']}>
            <Image
              src="/images/client/create/img-recruitment-offer-00@3x.png"
              alt="クラウドキャスティング"
              width="112"
              height="130"
              objectFit="contain"
            />
          </div>
          <div className={style['content-top-2']}>
            <span className={style['span-1']}>募集オファー</span>
            <p className={style['span-2']}>多数の応募者から選定できるオファーです</p>
            <p className={style['span-3']}>
              参加意向のある登録キャストを広く募ることができるオファーです。
              <br />
              多くの候補者の中から選びたい場合などにご活用ください。
            </p>
          </div>
          <div className={style['content-top-3']}>
            <div className={style['top-3-content']}>
              <div>
                <Image
                  src="/images/client/create/lv-1-icon-chack-3-copy-1.png"
                  alt="クラウドキャスティング"
                  width="16"
                  height="11"
                />
                <span className={style['span-1']}>商品体験・ PRしてくれるイフルエンサーを募る</span>
              </div>
              <div>
                <Image
                  src="/images/client/create/lv-1-icon-chack-3-copy-1.png"
                  alt="クラウドキャスティング"
                  width="16"
                  height="11"
                />
                <span className={style['span-1']}>撮影に参加するモデルを近隣県から募る</span>
              </div>
              <div>
                <Image
                  src="/images/client/create/lv-1-icon-chack-3-copy-1.png"
                  alt="クラウドキャスティング"
                  width="16"
                  height="11"
                />
                <span className={style['span-1']}>企画に参加してくれる人を大量起用する</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      <div className={style['content-container-2']}>
        <div className={style['content-body']}>
          <ul className={style['box-list']}>
            <li className={style['box-list-item']}>
              <div className={style['item-left']}>
                <span className={style['span-1']}>STEP.1</span>
                <span className={style['span-2']}>オファー登録・申請する</span>
                <span className={style['span-3']}>
                  ご希望の日程・金額・参加条件等を記載し、申請してください。
                  <br />
                  オファー内容を事務局が確認し承認するとキャストに公開されます。
                  <br />
                  ご相談も承ります。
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
                <div className={style['item-image-1']}></div>
              </div>
            </li>
            <li className={style['box-list-item']}>
              <div className={style['item-left']}>
                <span className={style['step-2']}>STEP.2</span>
                <span className={style['span-2']}>候補者を選ぶ</span>
                <span className={style['span-3']}>
                  オファーへの参加を希望するキャストの中から起用者を選定して決済に進んでください。
                </span>
              </div>
              <div className={style['item-right']}>
                <div className={style['item-button']}>
                  <Link href="https://guide.cloudcasting.jp/howtouse/select/">
                    <a className={style['item-button-1']} target="_blank">
                      キャスト選考方法
                    </a>
                  </Link>
                  <Link href="https://guide.cloudcasting.jp/mmg-backnumber/candidates/">
                    <a className={style['item-button-2']} target="_blank">
                      候補者リスト作成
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
                  決済するとキャストと直接メッセージでやりとりを行う事ができます。
                  <br />
                  当日の確認など打ち合わせを行ってください。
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
      </div>
      <div className={style['content-container-3']}>
        <Link href="/client/recruitment/">
          <a className={style['item-button-text-search']}>募集オファー作成</a>
        </Link>
      </div>
    </>
  )
}

export default JobCreate
