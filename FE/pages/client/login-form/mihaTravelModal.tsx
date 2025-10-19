import style from './mihaTravelModal.module.css'
import { Dialog } from '@mui/material'
import { useState, useEffect, useRef } from 'react'

const MihaTravelModal = ({ show, handleCloseModal, handleConfirm }: any) => {

  const [showButton, setShowButton] = useState(false)
  const [rendered, setRendered] = useState(false)
  const [windowSize, setWindowSize] = useState(1024)
  const agreementRef = useRef<HTMLDivElement | null>(null)

  const handleScroll = () => {
    if (agreementRef.current != null) {
      const scrollPosition = agreementRef.current.scrollTop
      const elementHeight = agreementRef.current.offsetHeight
      const scrollHeight = agreementRef.current.scrollHeight
      if (scrollPosition >= scrollHeight - elementHeight) {
        setShowButton(true)
      }
    }
  }

  useEffect(() => {
    const agreementElement = agreementRef.current
    if (agreementElement) {
      handleScroll()
      agreementElement.addEventListener('scroll', handleScroll)
    }

    return () => {
      if (agreementElement) {
        agreementElement.removeEventListener('scroll', handleScroll)
      }
    }
  }, [rendered])

  useEffect(() => {
    setRendered(!rendered)
  }, [])

  useEffect(() => {
    setRendered(!rendered)
  }, [])

  useEffect(() => {
    const handleSize = () => {
      setWindowSize(window.innerWidth)
    }
    handleSize()
    window.addEventListener('resize', handleSize)
    return () => {
      window.removeEventListener('resize', handleSize)
    }
  }, [])
  
  return (
    <>
      <Dialog
        onClose={(event, reason) => {
          if (reason === 'escapeKeyDown') {
            window.location.href = '/'
          }
        }}
        open={show}
        maxWidth="xl"
        PaperProps={{
          style: {
            borderRadius: '5px',
            padding: '0',
            boxShadow: '0 5px 15px 0 rgba(0, 0, 0, 0.5) !important',
            width: '800px',
          },
        }}
        sx={{
          '& .MuiDialog-container': {
            alignItems: 'baseline',
            overflowY: 'auto',
          },
          '& .MuiBackdrop-root': {
            opacity: '0.6 !important',
          },
          '& .MuiDialog-paper': {
            maxHeight: 'unset',
            overflowY: 'hidden',
            boxShadow: '0 5px 15px 0 rgba(0, 0, 0, 0.5) !important',
            marginTop: `${windowSize > 768 ? '100px' : '12px'}`,
            marginX: `${windowSize > 768 ? 'auto' : '12px'}`,
          },
        }}
      >
        <div className={style['miha-agreement']}>
          <p className={style['miha-agreement__close']}>
            <div className={style['miha-agreement__close-button']} onClick={handleCloseModal}></div>
          </p>
          <div className={`${style['miha-agreement__top']} ${style['pc']}`}>
            本サービスは楽天トラベルご参画のサービス提供者さま
            <br />
            （宿泊施設さま、運送機関さま、レンタカー事業者さま又は旅行会社さま等）限定でご利用いただけるサービスです。
            <br />
            サービスご利用をご検討の楽天トラベルサービス提供者さまは担当営業までご連絡ください。
          </div>
          <div className={style['miha-agreement__main']}>
            <p className={style['miha-agreement__title']}>
              MIHA Casting
              <br className={style['sp']} />利用特約 同意確認
            </p>
            <p className={style['miha-agreement__text']}>
              MIHA Casting
              のご利用には本特約に同意いただく必要があります。本規約に同意いただいた後、お申込み時に頂いたメールアドレス宛に発行された
              <br />
              ID（メールアドレス）/ パスワードでログインし、本サービスをご利用ください。
            </p>
            <div id="agreement" className={style['miha-agreement__contents']} ref={agreementRef}>
              <p>
                <a href="https://guide.cloudcasting.jp/terms/" target="_blank" rel="noreferrer">
                  CLOUDCASTING利用規約はこちら
                </a>
              </p>
              <h3 className={style['miha-agreement__contents__first-h3']}>第１条（目的）</h3>
              本特約は、ＢＩＪＩＮ＆Ｃｏ．株式会社（以下「弊社」といいます）が運営するウェブサイト「MIHA
              Casting」（以下、当該ウェブサイト又は当該ウェブサイトで提供されるサービスを「本サービス」といいます）を利用するクライアント（以下「クライアント」といいます）が遵守すべき事項を定めたものです。クライアントは、本特約に従い、本サービスを利用するものとします。
              <h3>第２条（CLOUDCASTING利用規約の適用）</h3>
              <ol>
                <li>
                  本サービスのご利用については、本特約のほか、弊社が別途定めるCLOUDCASTING利用規約（以下「CC利用規約」といいます）が適用されます。なお、CC利用規約に定める「本サービス」については、本特約で定める「本サービス」に読み替えて適用されます。
                </li>
                <li>
                  本特約において使用する用語は、本特約で特段の定めのない限り、CC利用規約と同一の定義を適用します。主要な用語はCC利用規約第２条で定義していますが、一部の用語はCC利用規約の各条項で定義していますのでご確認ください。
                </li>
                <li>
                  CC利用規約と本特約の定めが矛盾・抵触する場合、当該矛盾・抵触する部分については、本特約の定めが優先するものとします。
                </li>
              </ol>
              <h3>第３条（本特約の改正）</h3>
              本特約は、弊社が効力発生日を定め、本特約を改正する旨及び改正後の本特約の内容並びに改正の効力発生日を原則として効力発生日の１か月前から本サービスのウェブサイトに掲示することにより、効力発生日に改正されるものとします。クライアントは、本特約改正後に本サービスを利用した場合は、改正された本特約の内容に同意したものとみなされます。
              <h3>第４条（本サービスの利用）</h3>
              <ol>
                <li>
                  本サービスは、楽天グループ株式会社（以下「楽天」といいます）が運営するインターネット総合旅行サイト「楽天トラベル」において楽天と契約する宿泊施設、運送機関、レンタカー事業者または旅行会社等（個人事業主の方はご利用いただくことができません。以下総称して「サービス提供者」といいます）の皆さまだけが、「楽天トラベル」にて自ら掲載する施設及びサービスを宣伝するために利用することができる、サービス提供者の皆さま専用のCLOUDCASTINGです。サービス提供者であるクライアントは、本サービスを利用するにあたり、自己の施設及びサービスの宣伝目的であっても、楽天トラベル以外への誘導を行ってはならないものとします。
                </li>
                <li>
                  本サービスのご利用にあたっては、本特約に同意するとともに、楽天に対し、楽天が指定する方法で申し込む必要があり、弊社には楽天から当該利用申込が通知されます。
                </li>
                <li>
                  前項の利用申込に対し、弊社が本サービスのクライアントアカウントを発行したときに、当該クライアントと弊社との間で本特約（CC利用規約を含みます）を契約内容とする本サービスの利用契約（個別契約に共通する基本的事項を定める契約）が締結されるものとし、弊社が指定する日（原則として毎月１日とし、土日祝日の場合は弊社の翌営業日とします。以下「利用開始日」といいます）から本サービスの利用を開始することができます。
                </li>
              </ol>
              <h3>第５条（本サービスの利用条件）</h3>
              <ol>
                <li>
                  クライアントは、本サービスの代金の取り扱いについて、以下の条件にあらかじめ同意するものとします。
                  <br />
                  <ol>
                    <li>
                      本サービスのシステム利用料は、サブスクリプション（自動継続）利用として、毎月１日から末日を対象として１アカウントあたり月額50,000円（税別）とします。弊社は、当該システム利用料の請求業務を、楽天及び楽天のグループ会社であるMIHA株式会社（以下「楽天グループ」といいます）に委託します。クライアントは、楽天グループが指定する期日までに、楽天グループが指定する方法で、システム利用料を支払うものとします（支払いにかかる手数料はクライアントの負担とします）。
                    </li>
                    <li>
                      システム利用料とは別に、個別契約毎のキャスト報酬（以下「代金」といいます）が発生します。クライアントは弊社に対し、本サービスで利用可能な支払手段にて、代金を支払うものとします。具体的な発生タイミング・支払手段等についてはCC利用規約の「クライアントの弊社に対する支払い」規定に定めるとおりとします。
                    </li>
                    <li>
                      毎月１日から末日までの間に本サービスの利用がなかった場合、代金は発生しませんが、月額固定のシステム利用料は発生します。
                    </li>
                  </ol>
                </li>
                <li>
                  本サービスのご利用には、以下の条件がクライアントに適用されます。
                  <br />
                  <ol>
                    <li>
                      本サービスを利用してキャスティングすることができるのは、本サービスに登録されているキャストのうち、インスタグラマーに限られます。
                    </li>
                    <li>
                      本サービスでオファーできる依頼内容は、次の３点に限られます。 <br />
                      <p className={style['miha-agreement__contents__num']}>
                        ①Instagramのフィード投稿
                        <br />
                        ②Instagramのストーリーズ投稿
                        <br />
                        ③クリエイティブの制作、コンテンツの二次利用
                      </p>
                    </li>
                    <li>クライアントがキャストをキャスティングできる人数に制限はありません。</li>
                    <li>キャスト報酬として設定できる金額に制限はありません。</li>
                  </ol>
                </li>
              </ol>
              <h3>第６条（本サービスの利用契約期間）</h3>
              本サービスの利用契約期間は、利用開始日から当月末日までとします。ただし、毎月１５日までにクライアントから楽天に対し、楽天が指定する方法で何らの申し出がない場合、本サービスの利用契約期間は期間満了日の翌日から１か月間延長されるものとし、以後も同様とします。
              <h3>第７条（利用登録の解除）</h3>
              <ol>
                <li>
                  クライアントは、毎月１５日までに、楽天に対し、楽天が指定する方法で申し出ることにより、楽天から弊社にその旨通知され、当月末日に本サービスの利用登録及び弊社との契約を解除（以下「退会」といいます）することができます。ただし、終了していない個別契約がある場合は、当該個別契約が終了した時点で退会の効力が発生するものとします。
                </li>
                <li>
                  クライアントが、本特約またはCC利用規約に違反した場合、弊社はクライアントに対して何らの責任を負わずに、クライアントを本サービスから強制的に退会させ、個別契約を解約することができます。
                </li>
              </ol>
              <h3>第８条（個別契約のキャンセル）</h3>
              <ol>
                <li>
                  クライアントは、いつでも弊社との間の個別契約を解約することができます。ただし、解約理由にかかわらず、CC利用規約「クライアントと弊社との間の個別契約のキャンセル」規定に定めるキャンセル手数料が発生するものとします。
                </li>
                <li>
                  キャンセル手数料の金額等は、CC利用規約「クライアントと弊社との間の個別契約のキャンセル」規定に定めるとおりとします。ただし、本サービスにおいては、当該キャンセル手数料が３，０００円（税別）を下回る場合のキャンセル手数料は３，０００円（税別）とします。
                </li>
                <li>
                  弊社は、いつでもクライアントとの間の個別契約を解約することができます。当該解約の条件等については、CC利用規約「クライアントと弊社との間の個別契約のキャンセル」規定に定めるとおりとします。
                </li>
              </ol>
              <h3>第９条（再委託）</h3>
              弊社は、個別の通知や同意を取得することなく、本サービスの提供、本特約及びCC利用規約に定める弊社の業務の全部又は一部を第三者に委託することができるものとします。
              <h3>第１０条（譲渡禁止）</h3>
              クライアントは、本特約、CC利用規約及び個別契約に基づく権利及び義務の全部又は一部を第三者に譲渡し、承継させ、又は担保の目的に供してはならないものとします。
              <h3>第１１条（準拠法・管轄裁判所）</h3>
              <ol>
                <li>本特約は日本法に準拠し、日本法に従って解釈されるものとします。</li>
                <li>
                  本特約のいずれかの条項又はその一部が、法令等により無効又は執行不能と判断された場合であっても、本特約の残りの規定及び一部が無効又は執行不能と判断された規定の残りの部分は、継続して完全に効力を有するものとします。
                </li>
                <li>
                  本特約又は本サービスに起因又は関連してクライアントと弊社との間に紛争又は疑義が生じた場合、都度誠意をもって協議し、解決を図るものとしますが、協議にて解決できない場合には、東京地方裁判所を第一審の専属的合意管轄裁判所とします。
                </li>
              </ol>
              <div className={style['miha-agreement__contents__under']}>
                <p>以上</p>
                <p>２０２２年７月１５日制定</p>
              </div>
              <p>
                <a href="https://guide.cloudcasting.jp/terms/" target="_blank" rel="noreferrer">
                  CLOUDCASTING利用規約はこちら
                </a>
              </p>
            </div>
            <div className={style['miha-agreement__flex']}>
              <p className={style['miha-agreement__btn']} onClick={handleCloseModal}>
                <div className={`${style['miha-agreement__btn__cancel']} ${style['miha-agreement__btn-text']}`}>
                  キャンセル
                </div>
              </p>
              <p className={style['miha-agreement__btn']}>
                <div
                  onClick={handleConfirm}
                  className={`${
                    showButton
                      ? style['miha-agreement__btn__agree--green']
                      : style['miha-agreement__btn__agree--nonactive']
                  } ${style['miha-agreement__btn-text']}`}
                >
                  同意する
                </div>
              </p>
            </div>
          </div>
        </div>
      </Dialog>
    </>
  )
}

export default MihaTravelModal
