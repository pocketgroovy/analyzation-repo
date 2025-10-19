import Head from 'next/head'
import React, { ChangeEvent, Fragment, MouseEvent, MouseEventHandler, useEffect, useMemo, useState } from 'react'
import { GetServerSideProps, NextPage } from 'next'
import HeaderLoginAlliance from '../../../../components/ProfilePage/Header/headerLoginAlliance'
import clientResource from '../../../../services/clientResource'
import allianceRecource from '../../../../services/allianceResource'
import SideBar from '~/pre/common/sidebar'
import PostHeader from '../../../../components/pre/common/post-header'
import PostFooter from '../../../../components/ProfilePage/Footer/alliance/PostFooter'
import FooterAlliance from '../../../../components/ProfilePage/Footer/alliance'
import CastFooter from '../../../../components/pre/common/cast-footer'
import styles from './cancel.module.css'
import ImageSelect, { TypeModel } from '../../../../components/client/selectImage'
import { Backdrop, CircularProgress, Dialog, Divider, Stack } from '@mui/material'
import _ from 'lodash'
import { areAllPropertiesNotEmpty } from '../../../../utils/checkEmptyObject'
import { useRouter } from 'next/router'
import Link from 'next/link'
import { serialize } from 'cookie'

export type CancelRequestBody = {
  jobToken: string
  profilesCode: string[]
  cancelType: string
  reason: string
}
const initialValueCancel = {
  jobToken: '',
  profilesCode: [],
  cancelType: '',
  reason: '',
}
const Cancel: NextPage = ({ client, alliance, authCookie, xsrfToken, subdomain }: any) => {
  const [cancel, setCancel] = useState<CancelRequestBody>(initialValueCancel)
  const [error, setError] = useState({
    jobToken: '',
    profilesCode: '',
    cancelType: '',
    reason: '',
  })
  const router = useRouter()
  const [isLoading, setIsLoading] = useState<boolean>(false)
  const [step, setStep] = useState<0 | 1>(0)
  const [jobTokenId, setJobTokenId] = useState<string>('')
  const [dataModel, setDataModel] = useState<TypeModel[]>([])
  const [isOpenTokenError, setIsOpenTokenError] = useState<boolean>(false)
  const [isOpenCancelError, setIsOpenCancelError] = useState<boolean>(false)
  const [messsageError, setMesssageError] = useState<string>('')
  const [isOpenModalSuccess, setIsOpenModalSuccess] = useState<boolean>(false)
  const listModelSelected = useMemo(() => {
    const list = dataModel.filter((element) => {
      for (let item of cancel.profilesCode) {
        if (element.profileCode === item) return true
      }
      return false
    })
    return list
  }, [cancel.profilesCode, dataModel])

  useEffect(() => {
    const checkObject = areAllPropertiesNotEmpty(cancel)
    if (!checkObject && step === 1) {
      setStep(0)
    }
  }, [cancel, step])

  const handleChangeJobId = (e: ChangeEvent<HTMLInputElement>) => {
    const value = e.target.value.trimStart()
    setJobTokenId(value.slice(0, 50))
    setError({ ...error, jobToken: '' })
  }
  const handleSubmitJobID = async () => {
    try {
      setIsLoading(true)
      const response = await clientResource.getCastData(jobTokenId, {
        Cookie: authCookie,
        host: subdomain,
        'X-HOST': subdomain,
        'Access-Control-Allow-Origin': 'http://localhost:3000/',
      })
      const newCancelObject = { ...initialValueCancel, jobToken: jobTokenId }
      setCancel(newCancelObject)
      setDataModel(response.data)
      setIsLoading(false)
    } catch (error) {
      setIsLoading(false)
      if (error) {
        setIsOpenTokenError(true)
        setDataModel([])
        setCancel(initialValueCancel)
      }
    }
  }
  const handleChangeNote = (e: ChangeEvent<HTMLTextAreaElement>) => {
    const value = e.target.value.trimStart()
    const newCancelObject = { ...cancel, reason: value.slice(0, 500) }
    setCancel(newCancelObject)
    setError({ ...error, reason: '' })
  }
  const handleChangeModels = (profileCode: string) => {
    let listId = [...cancel.profilesCode] as string[]
    if (listId.includes(profileCode)) {
      listId = listId.filter((element) => element !== profileCode)
    } else {
      listId.push(profileCode)
    }
    const newObject = { ...cancel, profilesCode: listId }
    setCancel(newObject)
    setError({ ...error, profilesCode: '' })
  }
  const handleChangeType = (e: MouseEvent<HTMLInputElement>) => {
    const value = (e.target as HTMLInputElement).value
    let newCancelObject = { ...cancel }
    if (cancel.cancelType === value) {
      newCancelObject.cancelType = ''
    } else {
      newCancelObject.cancelType = value
    }
    setCancel(newCancelObject)
    setError({ ...error, cancelType: '' })
  }
  const handleNext = () => {
    for (var property in error) {
      if ((error as any)[property]) {
        return
      }
    }
    setStep(1)
    window.scrollTo({
      top: 0,
      left: 0,
      behavior: 'smooth',
    })
  }

  const handlePreview = () => {
    let object = {
      ...error,
    }
    for (var property in cancel) {
      if (_.isEmpty((cancel as any)[property])) {
        ;(object as any)[property] = true
      }
    }
    setError(object)
    handleNext()
  }

  const handleSubmit = async () => {
    try {
      setIsLoading(true)
      const response = await clientResource.postCancelCast(cancel, {
        Cookie: authCookie,
        host: subdomain,
        'X-HOST': subdomain,
      })
      if (response) {
        setIsOpenModalSuccess(true)
      }
      setIsLoading(false)
    } catch (err: any) {
      setIsLoading(false)
      setMesssageError(err.response.data.message)
      setIsOpenCancelError(true)
    }
  }

  const handleEnter = (e: any) => {
    e.preventDefault()
    if (e.keyCode === 13 && jobTokenId) {
      handleSubmitJobID()
    }
  }
  const handleDirect = () => {
    router.push('/client/settlement')
  }
  const handleReturn = () => {
    if (areAllPropertiesNotEmpty(cancel)) {
      setJobTokenId(cancel.jobToken)
      setStep(0)
      window.scrollTo({
        top: 0,
        left: 0,
        behavior: 'smooth',
      })
    }
  }
  return (
    <Fragment>
      <Head>
        <title>
          モデル、インフルエンサー、タレント、芸能人、講演会講師のキャスティング、出演・仕事依頼ならCLOUDCASTING
        </title>
        <meta name="referrer" content="no-referrer-when-downgrade"></meta>
      </Head>
      {alliance ? (
        <HeaderLoginAlliance alliance={alliance} client={client} />
      ) : (
        <PostHeader data={{}} client={client} isShowIconGuide={true} />
      )}
      <SideBar active={1}></SideBar>
      {!step ? (
        <div className={styles.cancel_container}>
          <div className={styles.cancel_header}>キャンセル申請</div>
          <Stack flexDirection={'column'} bgcolor={'#fff'} paddingX={3}>
            <div className={styles.cancel_input_job}>
              <div className={styles.cancel_title}>
                <div className={styles.cancel_title_text_Job}>
                  対象のオファーID <span>必須</span>
                </div>
                <div style={{ fontSize: '12px', marginTop: '5px', lineHeight: '12px' }}>（半角英数字）</div>
              </div>
              <div className={styles.cancel_value}>
                <div className={styles.cancel_value_input}>
                  <input type="text" value={jobTokenId} onChange={handleChangeJobId} onKeyUp={handleEnter} />
                  <button disabled={!jobTokenId} onClick={() => handleSubmitJobID()}>
                    決定
                  </button>
                </div>
                <div className={`${styles.cancel_textNotes} ${styles.cancel_textNotes__first}`}>
                  <span>キャンセルの対象となるオファーIDをご記入ください。</span>
                </div>
                <div className={styles.cancel_textNotes}>
                  <span>
                    ※対象となるオファーは決済済みのオファーのみです。決済前の場合は
                    <Link href="https://cloudcasting.jp/contact/">
                      <a target="_blank" rel="noreferrer">
                        お問い合わせ
                      </a>
                    </Link>
                    ください。
                  </span>
                </div>
                {error.jobToken ? <div className={styles.error_text}>※必須項目です</div> : <></>}
              </div>
            </div>
            <Divider sx={{ borderColor: '#e5e8ec' }} />
            {dataModel.length > 0 ? (
              <>
                <div className={styles.cancel_input_job}>
                  <div className={styles.cancel_title}>
                    <div className={styles.cancel_title_text}>
                      対象キャスト <span>必須</span>
                    </div>
                  </div>
                  <div className={styles.cancel_value}>
                    <div className={styles.cancel_textNotes}>キャンセルの対象となるキャストを選択してください。</div>
                    <div>
                      <ImageSelect cancel={cancel} handleChangeModels={handleChangeModels} data={dataModel} />
                    </div>
                    {error.profilesCode ? <div className={styles.error_text}>※必須項目です</div> : <></>}
                  </div>
                </div>
                <Divider sx={{ borderColor: '#e5e8ec' }} />
                <div className={styles.cancel_input_job}>
                  <div className={styles.cancel_title}>
                    <div className={styles.cancel_title_text}>
                      キャンセル区分 <span>必須</span>
                    </div>
                  </div>
                  <div className={styles.cancel_value}>
                    <div>
                      <div className={styles.result__condition}>
                        <div className={styles.condition__box}>
                          <div>
                            <input
                              type="radio"
                              id="condition1"
                              name="condition"
                              value="CAST"
                              onClick={handleChangeType}
                              checked={cancel.cancelType === 'CAST'}
                            />{' '}
                            <label htmlFor="condition1"> キャスト都合</label>
                          </div>
                          <div>
                            <input
                              type="radio"
                              id="condition2"
                              name="condition"
                              value="CLIENT"
                              onClick={handleChangeType}
                              checked={cancel.cancelType === 'CLIENT'}
                            />{' '}
                            <label htmlFor="condition2"> クライアント都合</label>
                          </div>
                        </div>
                      </div>
                    </div>
                    {error.cancelType ? <div className={styles.error_text}>※必須項目です</div> : <></>}
                  </div>
                </div>
                <Divider sx={{ borderColor: '#e5e8ec' }} />
                <div className={styles.cancel_input_textArea}>
                  <div className={styles.cancel_title}>
                    <div className={styles.cancel_title_text}>
                      キャンセル理由 <span>必須</span>
                    </div>
                  </div>
                  <div className={styles.cancel_value}>
                    <div>
                      <textarea maxLength={500} value={cancel.reason} onChange={handleChangeNote} />
                      <div className={styles.cancel_textNotes}>
                        <span>キャンセル理由を詳しくご記入いただけると、スムーズな応対が可能です。</span>
                      </div>
                    </div>
                    {error.reason ? <div className={styles.error_text}>※必須項目です</div> : <></>}
                  </div>
                </div>
                <Divider sx={{ borderColor: '#e5e8ec' }} />
                <div className={styles.cancel_footer}>
                  <button disabled={!areAllPropertiesNotEmpty(cancel) || !jobTokenId} onClick={() => handlePreview()}>
                    入力内容の確認
                  </button>
                </div>
              </>
            ) : (
              <></>
            )}
          </Stack>
        </div>
      ) : (
        <div className={styles.cancel_container}>
          <div className={styles.cancel_header}>キャンセル申請内容確認</div>
          <Stack flexDirection={'column'} bgcolor={'#fff'} paddingX={3}>
            <div className={styles.cancel_preview_stack}>
              <div className={styles.cancel_title}>
                <div className={styles.cancel_title_text}>対象のオファーID</div>
              </div>
              <div className={styles.cancel_value}>
                <div className={styles.value_text_preview}>{cancel.jobToken}</div>
              </div>
            </div>
            <Divider sx={{ borderColor: '#e5e8ec' }} />
            <div className={styles.cancel_preview_stack}>
              <div className={styles.cancel_title}>
                <div className={styles.cancel_title_text}>対象キャスト</div>
              </div>
              <div className={styles.cancel_value}>
                <div>
                  <ImageSelect
                    cancel={cancel}
                    handleChangeModels={handleChangeModels}
                    data={listModelSelected}
                    isPreview={true}
                  />
                </div>
              </div>
            </div>
            <Divider sx={{ borderColor: '#e5e8ec' }} />
            <div className={styles.cancel_preview_stack}>
              <div className={styles.cancel_title}>
                <div className={styles.cancel_title_text}>キャンセル区分</div>
              </div>
              <div className={styles.cancel_value}>
                <div className={styles.value_text_preview_2}>
                  {cancel.cancelType === 'CLIENT' ? 'クライアント都合' : 'キャスト都合'}
                </div>
              </div>
            </div>
            <Divider sx={{ borderColor: '#e5e8ec' }} />
            <div className={styles.cancel_preview_stack}>
              <div className={styles.cancel_title}>
                <div className={styles.cancel_title_text}>キャンセル理由</div>
              </div>
              <div className={styles.cancel_value}>
                <div className={styles.value_text_preview_2}>{cancel.reason}</div>
              </div>
            </div>
            <Divider sx={{ borderColor: '#e5e8ec' }} />
            <div className={styles.canncel_confirm__footer}>
              <button className={styles.button__return} onClick={() => handleReturn()}>
                修正する
              </button>
              <button className={styles.button__submit} onClick={() => handleSubmit()}>
                キャンセル申請を送る
              </button>
            </div>
          </Stack>
        </div>
      )}
      <Dialog maxWidth="xs" open={isOpenTokenError}>
        <div className={styles.modal_error}>
          <div className={styles.modal_title}>該当のオファーが存在しません</div>
          <div className={styles.modal_content}>
            <span>対象のオファーIDをご確認ください。</span>
          </div>
        </div>
        <div className={styles.modal__footer}>
          <button onClick={() => setIsOpenTokenError(false)}>はい</button>
        </div>
      </Dialog>
      <Dialog maxWidth="xs" open={isOpenCancelError}>
        <div className={styles.modal_error}>
          <div className={styles.modal_content}>
            <span>{messsageError}</span>
          </div>
        </div>
        <div className={styles.modal__footer}>
          <button onClick={() => setIsOpenCancelError(false)}>はい</button>
        </div>
      </Dialog>
      <Dialog maxWidth="xs" open={isOpenModalSuccess}>
        <div className={styles.modal_error}>
          <div className={styles.modal_content}>
            <span>キャンセルが申請されました</span>
          </div>
        </div>
        <div className={styles.modal__footer}>
          <button onClick={() => handleDirect()}>はい</button>
        </div>
      </Dialog>
      <Dialog open={isLoading}>
        <Backdrop
          sx={{ background: 'transparent', color: '#fff', zIndex: (theme) => theme.zIndex.drawer + 1 }}
          open={isLoading}
        >
          <Stack gap={1} justifyContent="center" alignItems="center">
            <CircularProgress color="inherit" />
          </Stack>
        </Backdrop>
      </Dialog>
      {alliance ? (
        <div>
          <PostFooter alliance={alliance} />
          <FooterAlliance footer={alliance} />
        </div>
      ) : (
        <CastFooter />
      )}
    </Fragment>
  )
}
export const getServerSideProps: GetServerSideProps = async ({ params, req, res }) => {
  const xsrfToken = req.cookies['XSRF-TOKEN'] ?? ''
  const sessionToken = req.cookies['SESSION'] ?? ''
  const subdomain = req.headers['host'] ?? ''
  const authCookie = `XSRF-TOKEN=${xsrfToken};SESSION=${sessionToken}`

  let isLoginObj = await clientResource.isLogin(authCookie, subdomain)
  let isLoginAllianceObj = await allianceRecource.isAllianceLogin(authCookie, subdomain)
  let clientInfo = await clientResource.getClientInfo(authCookie, subdomain)
  let alliance = await allianceRecource.getAlliance(authCookie, subdomain)
  let isLogin = isLoginObj?.data ?? false
  let isAllianceLogin = isLoginAllianceObj?.data ?? false
  let allianceInfo = alliance?.data ?? null
  let client = clientInfo?.data ?? null
  
  if (!isLogin && !isAllianceLogin) {
    const reqUrl = req?.url ?? '/client/top'
    const cookieStrings = serialize('redirect-url', reqUrl, {
      path: '/',
      httpOnly: false,
      expires: new Date(Date.now() + 300000),
    })
    res.setHeader('Set-Cookie', cookieStrings)
    return {
      redirect: {
        permanent: false,
        destination: '/client/login-form',
      },
    }
  }
  return {
    props: {
      client: typeof client === 'object' ? client : null,
      alliance: typeof allianceInfo === 'object' ? allianceInfo : null,
      authCookie: authCookie,
      xsrfToken: xsrfToken,
      subdomain: subdomain,
    },
  }
}
export default Cancel
