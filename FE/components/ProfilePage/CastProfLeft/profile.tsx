import moment from 'moment'
import { calcAge, genderJa, getBirthplace, prefectureValue } from 'utils/myPage'
import style from './style.module.css'

const Profile = ({ data }: any) => {
  return (
    <>
      <div className={style['mypage-castprof-castbasic']}>
        <dl className={style['mypage-castprof-castbasic__table']}>
          <dt>キャスト名</dt>
          <dd>{data.modelOne.name}</dd>

          <dt>生年月日</dt>
          {data.modelOne.birthdate ? (
            <dd>
              {moment(data.modelOne.birthdate).format('YYYY-MM-DD')} {calcAge(data.modelOne.birthdate)}
            </dd>
          ) : (
            <dd>---</dd>
          )}

          <dt>性別</dt>
          {data.modelOne.gender ? <dd>{genderJa(data.modelOne.gender)}</dd> : <dd>---</dd>}

          <dt>在住都道府県</dt>
          {data.modelOne.currentPrefecturesId ? (
            <dd>{prefectureValue[data.modelOne.currentPrefecturesId]}</dd>
          ) : (
            <dd>---</dd>
          )}

          <dt>出身都道府県</dt>
          {data.modelOne.prefectureId ? <dd>{getBirthplace(data.modelOne.prefectureId)}</dd> : <dd>---</dd>}

          <dt>職業</dt>
          {data.modelOne.occupation ? <dd>{data.modelOne.occupation}</dd> : <dd>---</dd>}

          <dt>身長</dt>
          {data.modelOne.height ? <dd>{data.modelOne.height}cm</dd> : <dd>--- cm</dd>}
        </dl>
      </div>
    </>
  )
}

export default Profile
