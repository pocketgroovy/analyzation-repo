import React, { useEffect, useState } from 'react'
import { countryValue, prefectureValue, birthPlace, getCountryValue, getPrefectureValue, getBirthplaceValue } from '../../../../utils/jobConstant'
import LivingSearch from '~/client/search/livingSearch'
import style from './style/searchArea.module.css'

const SearchArea = React.memo(
  ({
    livingPlace,
    bornPlace,
    handleClickSearchArea,
    handleChangeSearchArea,
    livingCountryIds,
    livingPlaceIds,
    bornPlaceIds,
  }: any) => {
    const entries: [string, string][] = Object.entries(countryValue)
    const prefectureEtries: [string, string][] = Object.entries(prefectureValue)
    const birthPlaceEntries: [string, string][] = Object.entries(birthPlace)
    const [checkedLivingPlace, setCheckedLivingPlace] = useState(new Set<string>(livingPlaceIds))
    const [checkedLivingCountry, setCheckedLivingCountry] = useState(new Set<string>(livingCountryIds))
    const [checkedBirthPlace, setCheckedBirthPlace] = useState(new Set<string>(bornPlaceIds))
    const [checkedBirthCountry, setCheckedBirthCountry] = useState(new Set<string>())

    const checkLivingCountry = (livingCountry: string) => {
      const newcheckedLivingCountry = new Set(checkedLivingCountry)
      if (newcheckedLivingCountry.has(livingCountry)) {
        newcheckedLivingCountry.delete(livingCountry)
      } else {
        newcheckedLivingCountry.add(livingCountry)
      }
      setCheckedLivingCountry(newcheckedLivingCountry)
    }

    const checkLivingPlace = (livingPlace: string) => {
      const livingPlaces = new Set(checkedLivingPlace)
      if (livingPlaces.has(livingPlace)) {
        livingPlaces.delete(livingPlace)
      } else {
        livingPlaces.add(livingPlace)
      }
      setCheckedLivingPlace(livingPlaces)
    }

    const checkBirthCountry = (birthCountry: string) => {
      const newcheckedBirthCountry = new Set(checkedBirthCountry)
      if (newcheckedBirthCountry.has(birthCountry)) {
        newcheckedBirthCountry.delete(birthCountry)
      } else {
        newcheckedBirthCountry.add(birthCountry)
      }
      setCheckedBirthCountry(newcheckedBirthCountry)
    }

    const checkBirthPlace = (birthPlace: string) => {
      const newcheckedBirthPlace = new Set(checkedBirthPlace)
      if (newcheckedBirthPlace.has(birthPlace)) {
        newcheckedBirthPlace.delete(birthPlace)
      } else {
        newcheckedBirthPlace.add(birthPlace)
      }
      setCheckedBirthPlace(newcheckedBirthPlace)
    }

    useEffect(() => {
      if (!checkedLivingCountry.has('JP'))
        handleChangeSearchArea(Array.from(checkedLivingCountry), Array.from(checkedBirthPlace), [])
      else {
        handleChangeSearchArea(
          Array.from(checkedLivingCountry),
          Array.from(checkedBirthPlace),
          Array.from(checkedLivingPlace)
        )
      }
    }, [checkedLivingPlace, checkedLivingCountry, checkedBirthPlace])

    return (
      <>
        <div className={style['cast-search-area']}>
          <p className={style['cast-search-area__h']}>さらに絞り込む</p>
          <LivingSearch
            prefectureValue={prefectureEtries}
            countryValue={entries}
            area="在住"
            checkedLivingCountry={checkedLivingCountry}
            checkedLivingPlace={checkedLivingPlace}
            setCheckedLivingPlace={setCheckedLivingPlace}
            setCheckedLivingCountry={setCheckedLivingCountry}
            checkLivingCountry={checkLivingCountry}
            checkLivingPlace={checkLivingPlace}
            onSearch={handleClickSearchArea}
            getCountryValue={getCountryValue}
            getPrefectureValue={getPrefectureValue}
            textPlace={livingPlace}
          />
          <LivingSearch
            prefectureValue={birthPlaceEntries}
            countryValue={entries}
            area="出身"
            checkedLivingCountry={checkedBirthCountry}
            checkedLivingPlace={checkedBirthPlace}
            setCheckedLivingPlace={setCheckedBirthPlace}
            setCheckedLivingCountry={setCheckedBirthCountry}
            checkLivingCountry={checkBirthCountry}
            checkLivingPlace={checkBirthPlace}
            onSearch={handleClickSearchArea}
            getCountryValue={getCountryValue}
            getPrefectureValue={getPrefectureValue}
            textPlace={bornPlace}
          />
        </div>
      </>
    )
  }
)

SearchArea.displayName = 'SearchArea'
export default SearchArea
