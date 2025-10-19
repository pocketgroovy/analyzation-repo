import React, { useEffect, useState } from 'react';
import style from './castProfileSide.module.css';
import styleSideProfile from '../profile/leftSideProfile/sideProfile.module.css';
import Link from 'next/link';
import { getAge, getCountry } from '../../../utils/formats';
import ShareModal from '../../../components/ProfilePage/shareModal/Modal';
import ModalBenefitsOfLogin from '../../../components/ProfilePage/popupBenefitsOfLogin';
import Cookies from 'js-cookie';
import { FontAwesomeIcon } from "@fortawesome/react-fontawesome"; // Import the FontAwesomeIcon component
import { faBookmark } from "@fortawesome/free-regular-svg-icons"; // import the icons you need
import { formtSilderImageUrl } from '../../../utils/formats';

const ProfileSP = ({ data, setShowBenefits, showBenefits }: any) => {
  const [showShare, setShowShare] = useState(false)
  const [isLikeModel, setIsLikeModel] = useState<boolean>(data?.isLikeModel);
  const [isShowModalBookmark, setIsShowModalBookmark] = useState<boolean>(false);

  const getGender = () => {
    switch (data.model?.gender) {
      case 'female':
        return '女性';
        break;
      case 'male':
        return '男性';
        break;
      default:
        return '---';
    }
  };

  const onBookmarkModel = async () => {
    let xsrfToken = Cookies.get('XSRF-TOKEN');
    let sessionToken = Cookies.get('SESSION');
    let status;
    if (isLikeModel) {
      status = 0;
    } else status = 1;
    let response = await fetch('/api/model', {
      method: 'PUT',
      body: JSON.stringify({ modelId: data?.model?.userId, status: status, xsrfToken, sessionToken }),
    });
    //check if call api success
    if (200 == (response as any).status) {
      setIsLikeModel(!isLikeModel);
      setIsShowModalBookmark(true);
    }
  };

  return (
    <>
      <div className={styleSideProfile['pubprof-sidebox']}>
      {isShowModalBookmark && (
          <div className={styleSideProfile['modal']}>
            <div className={styleSideProfile['modal-content']}>
              <div className={styleSideProfile['modal-body']}>
                {isLikeModel ? 'お気に入りリストに登録しました' : 'お気に入りリストから削除しました'}
              </div>
              <div className={styleSideProfile['modal-footer']}>
                <button
                  className={styleSideProfile['btn'] + ' ' + styleSideProfile['btn-primary']}
                  onClick={() => setIsShowModalBookmark(false)}
                >
                  はい
                </button>
              </div>
            </div>
          </div>
        )}
        <div className={style['pubprof-sidebox__header']}>
          <span className={[style['pubprof-sidebox__header__bg'], style['usrimg_s']].join(' ')} style={{ backgroundImage: `url('${formtSilderImageUrl(data.imageSmall.bmsImageHash1)}')`, borderRadius : 'unset'}}>
          </span>
        </div>
        <div className={[style['pubprof-sidebox__icon'], style['usrimg_s']].join(' ')} style={{ backgroundImage: `url('${formtSilderImageUrl(data.model.bmsImageHash1)}')` }}>
        </div>
        <h1 className={style['pubprof-sidebox__name']}>{data.model.name}</h1>
        <p className={style['pubprof-sidebox__genre']} >{data.genre}</p>
        <ul className={style['pubprof-sidesns']}>


          {data.model.twitterName == null || data.model.twitterName == '' ? <div>
            <li className={[style['pubprof-sidesns__item'], style['twitter']].join(' ')} >{data.model.twitterFollowerCount ? data.model.twitterFollowerCount.toLocaleString() : 'なし'}</li>
          </div> : null}
          {data.model.twitterName != null && data.model.twitterName != '' ? <div>
            <a href={`https://twitter.com/${data.model.twitterName}`} target="_blank" rel="noreferrer">
              <li className={[style['pubprof-sidesns__item'], style['on'], style['twitter']].join(' ')}>{data.model.twitterFollowerCount ? data.model.twitterFollowerCount.toLocaleString() : '未取得'}</li>

            </a>
          </div> : null}


          {data.model.instagramAccount == null || data.model.instagramAccount == '' ? <div>
            <li className={[style['pubprof-sidesns__item'], style['instagram']].join(' ')} >{data.model.instagramFollowerCount ? data.model.instagramFollowerCount.toLocaleString() : 'なし'}</li>
          </div> : null}
          {data.model.instagramAccount && data.model.instagramAccount != '' ? <div >
            <a href={`https://www.instagram.com/${data.model.instagramAccount}`} target="_blank" rel="noreferrer">
              <li className={[style['pubprof-sidesns__item'], style['on'], style['instagram']].join(' ')}>{data.model.instagramFollowerCount ? data.model.instagramFollowerCount.toLocaleString() : '未取得'}</li>
            </a>
          </div> : null}
        </ul>

        <ul className={style['pubprof-sidesns']} style={data.extendWebsiteTop.length > 0 ? { marginBottom: '.8rem' } : { marginBottom: '3.2rem' }}>

          {data.model.sns == null ? <li className={[style['pubprof-sidesns__item'], style['youtube']].join(' ')}>なし</li> : null}
          {data.model.sns && data.model.sns.youtubeChannelUrl == null ? <div>
            <li className={[style['pubprof-sidesns__item'], style['youtube']].join(' ')}>{data.model.sns.youtubeChannelRegisteredCount ? data.model.sns.youtubeChannelRegisteredCount.toLocaleString() : 'なし'}</li>
          </div> : null}
          {data.model.sns && data.model.sns.youtubeChannelUrl ? <div >
            <a href="|${data.model.sns.youtubeChannelUrl}|" target="_blank" rel="noreferrer">
              <li className={[style['pubprof-sidesns__item'], style['on'], style['youtube']].join(' ')} >{data.model.sns.youtubeChannelRegisteredCount ? data.model.sns.youtubeChannelRegisteredCount.toLocaleString() : '未取得'}</li>
            </a>
          </div> : null}

          {!data.model.sns ? <li className={[style['pubprof-sidesns__item'], style['tiktok']].join(' ')}>なし</li> : null}
          {data.model.sns && !data.model.sns.tiktokUserId ? <div>
            <li className={[style['pubprof-sidesns__item'], style['tiktok']].join(' ')}>{data.model.sns.tiktokFollowerCount ? data.model.sns.tiktokFollowerCount.toLocaleString() : 'なし'}</li>
          </div> : null}
          {data.model.sns && data.model.sns.tiktokUserId ? <div>
            <a href={`https://www.tiktok.com/@${data.model.sns.tiktokUserId}`} target="_blank" rel="noreferrer">
              <li className={[style['pubprof-sidesns__item'], style['on'], style['tiktok']].join(' ')}>{data.model.sns.tiktokFollowerCount ? data.model.sns.tiktokFollowerCount.toLocaleString() : '未取得'}</li>
            </a>
          </div> : null}


          {!data.model.blogUrl == null || data.model.blogUrl == '' ? <div>
            <li className={[style['pubprof-sidesns__item'], style['blog']].join(' ')}>なし</li>
          </div> : null}
          {data.model.blogUrl && data.model.blogUrl != '' ? <div>
            <a href={data.model.blogUrl} target="_blank" rel="noreferrer">
              <li className={[style['pubprof-sidesns__item'], style['blog'], style['on']].join(' ')}>blog</li>
            </a>
          </div> : null}
        </ul>

        {data.extendWebsiteTop.length > 0 && (
          <ul
            className={style['pubprof-sidesns']}
            style={data.extendWebsiteTop.length > 0 ? { marginBottom: '.8rem' } : { marginBottom: '3.2rem' }}
          >
            {data.extendWebsiteTop?.map((item: any, index: any) => {
              return (
                <Link key={index} href={item?.url}>
                  <a target="_blank" rel="noreferrer">
                    <li
                      className={style['pubprof-sidesns__item'] + ' ' + style['on'] + ' ' + style[`extend`]}
                      style={{
                        background: `url(https://www.google.com/s2/favicons?domain=${item.url}) no-repeat left center/14px auto`,
                      }}
                    >
                      {item?.followerCount.toLocaleString()}
                    </li>
                  </a>
                </Link>
              );
            })}
          </ul>
        )}

        {data.extendWebsiteTop.length > 0 && (
          <ul
            className={style['pubprof-sidesns']}
            style={data.extendWebsiteBottom.length > 0 ? { marginBottom: '.8rem' } : { marginBottom: '3.2rem' }}
          >
            {data.extendWebsiteBottom?.map((item: any, index: any) => {
              return (
                <Link key={index} href={item?.url}>
                  <a target="_blank" rel="noopener noreferrer">
                    <li
                      className={style['pubprof-sidesns__item'] + ' ' + style['on'] + ' ' + style[`extend`]}
                      style={{
                        background: `url(https://www.google.com/s2/favicons?domain=${item.url}) no-repeat left center/14px auto`,
                      }}
                    >
                      {item?.followerCount.toLocaleString()}
                    </li>
                  </a>
                </Link>
              );
            })}
          </ul>
        )}

        {data.model.logo ? <div className={style['pubprof-sidebtn__production_logo']}>
          <img className={style['pubproof-sidebtn__production_logo__image']} src={data.model.logo.castGenreImage ? `/uploaded/castlist/${data.model.logo.tagCastListId}/${data.model.logo.castGenreImage}` : "/images/enterprise/prod-noimage.png"} width="60" height="60" />
          {data.model.logo.urlCode ? <a className={style['pubproof-sidebtn__production_logo__link']} href={`/castlist/${data.model.logo.urlCode}`} target="blank">所属キャスト一覧</a> : null}
        </div> : null}

        <ul className={style['pubprof-sideprof']}>
          <li className={style['pubprof-sideprof__item']}>
            <p className={style['pubprof-sideprof__th']}>キャスト名</p>
            <p className={style['pubprof-sideprof__td']}>{data.model.name}
            </p>
          </li>
          <li className={style['pubprof-sideprof__item']}>
            <p className={style['pubprof-sideprof__th']}>生年月日</p>
            <p className={style['pubprof-sideprof__td']}> {getAge(data.model.birthdate)}
            </p>

          </li>
          <li className={style['pubprof-sideprof__item']}>
            <p className={style['pubprof-sideprof__th']}>性別</p>
            <p className={style['pubprof-sideprof__td']}>{getGender()}
            </p>
          </li>
          <li className={style['pubprof-sideprof__item']}>
            <p className={style['pubprof-sideprof__th']}>在住</p>
            <p className={style['pubprof-sideprof__td']}>{getCountry(data.model?.country, data.model?.currentPrefecturesId)}</p>
          </li>
          <li className={style['pubprof-sideprof__item']}>
            <p className={style['pubprof-sideprof__th']}>出身都道府県</p>
            <p className={style['pubprof-sideprof__td']}>{data.prefectureLabel}
            </p>
          </li>
          <li className={style['pubprof-sideprof__item']}>
            <p className={style['pubprof-sideprof__th']}>職業</p>
            <p className={style['pubprof-sideprof__td']}>{!(data.model.occupation == null || data.model.occupation == '') ? data.model.occupation : '---'}
            </p>
          </li>
          <li className={style['pubprof-sideprof__item']}>
            <p className={style['pubprof-sideprof__th']}>身長</p>
            <p className={style['pubprof-sideprof__td']}>{(data.model.height && data.model.height > 1) ? data.model.height + 'cm' : '--- cm'}
            </p>
          </li>
        </ul>
        <ShareModal show={showShare} onClose={() => setShowShare(false)} model={data.model} />
        <ModalBenefitsOfLogin show={showBenefits} onClose={() => setShowBenefits(false)} profileCode={data.model.profileCode}></ModalBenefitsOfLogin>

        <div className={style['pubprof-sidebtn']}>
          {!data.isLogin && ((!data.role && !data.isAlliance) || (data.isAlliance && data.isAllianceCast && !data.role)) ? <a href="javascript:void(0)" className={style['pubprof-sidebtn__fav']} onClick={() => { setShowBenefits(true) }}>
            <FontAwesomeIcon style={{ fontSize: "12px", marginRight : '4px' }} icon={faBookmark}></FontAwesomeIcon>お気に入り</a> : null}
          {data.isLogin && ((!data.isAlliance && data.role) || (data.isAlliance && data.isAllianceCast && data.role)) ? <a href="javascript:void(0)"
            className={[style['pubprof-sidebtn__fav'], isLikeModel && data.isLogin ? style['active'] : null].join(' ')} onClick={onBookmarkModel}>
            <FontAwesomeIcon style={{ fontSize: "12px" , marginRight : '4px' }} icon={faBookmark}></FontAwesomeIcon>お気に入り</a> : null}
          <a href="javascript:void(0)" className={style['pubprof-sidebtn__share']} onClick={() => { setShowShare(true) }}>
            <span>SHARE</span>
          </a>
        </div>

      </div>
    </>

  );
};

export default ProfileSP;
