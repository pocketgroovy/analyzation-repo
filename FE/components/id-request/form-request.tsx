import React from 'react'

import style from '../../pages/withlab/id-request/style.module.css'
const FormRequest = ({ text }: { text: string }) => {
  return (
    <>
      <div className={style['form-header']}>クラウドキャスティング ID連携申請フォーム</div>
      <div className={style['form-note']}>
        <div className={style['form-note_content']}>
          <div className={style['form-note_title']}>
            <img src="/images/client/warn-icon_1.png" />
            <p style={{ marginLeft: '9px' }}>ご注意ください</p>
          </div>
          <div className={style['form-note_text']}>
            クラウドキャスティングの
            <span>「キャストアカウントをすでにお持ちの方で、{text} IDとの連携ができない方」</span>
            が連携を申請するためのフォームです。
          </div>
          <div className={style['form-note_img']}>
            {text == 'withLab' ? (
              <img src="/images/FE/client/group.png" />
            ) : (
              <img src="/images/FE/client/groupanehime.png" />
            )}
          </div>
          <div className={style['form-note_register']}>
            <div className={style['form-register']}>ご登録がまだの方は、マイページから新規登録をお願いします。</div>
            <div style={{ textAlign: 'center', marginTop: '22px' }}>
              {text == 'withLab' ? (
                <a href="https://withonline.jp/mypage">withマイページに戻る</a>
              ) : (
                <a href="https://cocreco.kodansha.co.jp/member/mypage">{text}マイページに戻る</a>
              )}
            </div>
          </div>
        </div>
      </div>
      <div className={style['form-IDlinkage']}>
        <div className={style['form-IDlinkage_title']}>ID連携の進め方</div>
        <div className={style['form-IDlinkage_step']} style={{ marginTop: '20px' }}>
          <div className={style['form-IDlinkage_stepBox']}>
            <div>
              <img className={style['img-step1']} src="/images/FE/client/step1.png" />
              <div className={style['after']}></div>
            </div>
            <div>
              <div className={style['form-IDlinkage_stepTitle']} style={{ marginTop: '16px' }}>
                連携申請
              </div>
              <div className={style['form-IDlinkage_stepText']}>
                入力フォームから、連携させるクラウドキャスティングのアカウント情報を入力の上、申請ください。
              </div>
            </div>
          </div>
        </div>
        <div>
          <div className={style['form-IDlinkage_stepBox']}>
            <div>
              <img className={style['img-step2']} src="/images/FE/client/step2.png" />
              <div className={style['after']}></div>
            </div>
            <div>
              <div className={style['form-IDlinkage_stepTitle']} style={{ marginTop: '14px' }}>
                事務局・{text == 'withLab' ? 'with' : text}編集部の確認・承認
              </div>
              <div className={style['form-IDlinkage_stepText']}>
                登録いただいた情報を運営事務局・{text == 'withLab' ? 'with' : text}
                編集部で確認の上、承認された場合、登録アドレスに設定変更完了のご連絡をいたします。
              </div>
            </div>
          </div>
        </div>
        <div>
          <div className={style['form-IDlinkage_stepBox']}>
            <div>
              <img className={style['img-step3']} src="/images/FE/client/step3.png" />
            </div>
            <div>
              <div className={style['form-IDlinkage_stepTitle']}>設定変更完了</div>
              <div className={style['form-IDlinkage_stepText']}>
                設定変更完了するとクラウドキャスティングのマイページから{text} IDの連携設定が可能になります。
              </div>
            </div>
          </div>
        </div>
        <div className={style['form-IDlinkage_note']}>
          ※
          クラウドキャスティングへ他団体からの紹介で登録されている場合、該当アカウントではID連携ができない場合がございます。この場合は、「
          {text == 'withLab' ? (
            <a href="https://withonline.jp/mypage">withマイページ</a>
          ) : (
            <a href="https://cocreco.kodansha.co.jp/member/mypage">{text}マイページ</a>
          )}
          」から新たにクラウドキャスティングのアカウントを作成いただく必要がございます。
        </div>
      </div>
    </>
  )
}

export default FormRequest
