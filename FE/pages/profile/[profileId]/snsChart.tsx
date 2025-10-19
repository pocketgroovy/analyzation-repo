import React, { useEffect, useState } from 'react'
import dynamic from 'next/dynamic'
import { chartOption, roundNumber, convertDate, convertTime } from 'utils/profile'

const ApexCharts = dynamic(() => import('react-apexcharts'), { ssr: false })

const SNSChart = ({
  sns,
  snsListDate,
  snsListFollower,
  snsListRate,
}: {
  sns: string
  snsListDate: number[]
  snsListFollower: number[]
  snsListRate: number[]
}) => {
  const [windowSize, setWindowSize] = useState(1024)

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
  
  let snsLegend = ['フォロワー数', 'エンゲージメント率']
  let youtubeLegend = ['登録者数', '平均再生回数']
  let twitterLegend = ['フォロワー数']
  let tiktokLegend = ['フォロワー数']

  const listCategories = snsListDate?.map((data: number, index: number) => {
    if (
      data == null ||
      (snsListRate[index] == null && snsListFollower[index] == null) ||
      (snsListRate[index] == 0.0 && snsListFollower[index] == null)
    )
      return
    return data
  })

  let dataCollumn = snsListFollower?.map((data: number) => {
    if (data) return roundNumber(data, 0)
    return null
  })

  let dataLine = snsListRate?.map((data: number, index: number) => {
    if (data != null && listCategories[index] != undefined) return roundNumber(data, 2)
    return null
  })

  let dataLabels = listCategories?.map((data: any) => {
    if (data == undefined) {
      return ''
    }
    return data && data.toString()
  })

  if (sns == 'twitter' || sns == 'tiktok') {
    dataLine = []
  }
  dataLine?.unshift(null)
  dataLabels?.unshift('')
  dataCollumn?.unshift(null)
  listCategories?.unshift(undefined)

  if (listCategories && listCategories.length > 1) {
    while (listCategories[1] === undefined) {
      listCategories.splice(1, 1)
      listCategories.push(undefined)
      dataLabels.splice(1, 1)
      dataLabels.push('')
      dataLine.splice(1, 1)
      dataLine.push(null)
      dataCollumn.splice(1, 1)
      dataCollumn.push(null)
    }
  }

  const options = {
    ...chartOption,
    tooltip: {
      fixed: {
        enabled: false,
        position: 'bottomRight',
        offsetX: 0,
        offsetY: 100,
      },
      showOnMarkerHover: true,
      enabled: true,
      enabledOnSeries: undefined,
      shared: false,
      followCursor: false,
      intersect: true,
      inverseOrder: false,
      custom: function ({ series, seriesIndex, dataPointIndex, w }: any) {
        const name1 = w.config.series[0].name
        const name2 = w.config.series[1].name
        let data1 = series[0][dataPointIndex]
        let data2 = series[1][dataPointIndex]

        let line1 = ''
        if (data1) {
          line1 =
            '<div class="tooltip-line">' +
            '<div class="label-name">' +
            '<div class="square1">' +
            '</div>' +
            name1 +
            '</div>' +
            '<div class="label-name">' +
            data1.toLocaleString('en') +
            '</div>' +
            '</div>'
        }
        let line2 = ''
        if (data2 != null) {
          let percent = '%'
          if (name2 == '平均再生回数') {
            percent = ''
            data2 = roundNumber(data2, 0)
          }

          line2 =
            '<div class="tooltip-line">' +
            '<div class="label-name">' +
            '<div class="square2">' +
            '</div>' +
            name2 +
            '</div>' +
            '<div class="label-name">' +
            data2.toLocaleString('en') +
            percent +
            '</div>' +
            '</div>'
        }
        if (!listCategories[dataPointIndex] || (line1 == '' && line2 == '')) return null
        return (
          '<div class="tooltip-box">' +
          '<div class="tooltip-date">' +
          convertTime(listCategories[dataPointIndex]) +
          '</div>' +
          line1 +
          line2 +
          '</div>'
        )
      },
    },
    labels: dataLabels,
    legend: {
      customLegendItems: sns == 'twitter' ? twitterLegend : sns == 'youtube' ? youtubeLegend : sns == 'tiktok' ? tiktokLegend : snsLegend,
      position: 'top' as const,
    },
    xaxis: {
      categories: listCategories,
      labels: {
        rotate: 0,
        rotateAlways: false,
        formatter: (val: any) => {
          return convertDate(val)
        },
      },
    },
    yaxis: [
      {
        labels: {
          formatter: (val: number) => roundNumber(val, 0).toLocaleString('en'),
        },
        tickAmount: 6,
      },
      {
        labels: {
          formatter: (val: number) => {
            if (sns == 'youtube') return roundNumber(val, 0).toLocaleString('en')
            else if (sns == 'twitter' || sns == 'tiktok') return ''
            else return roundNumber(val, 2).toString() + '%'
          },
        },
        opposite: true,
        tickAmount: 6,
      },
    ],
  }

  const series = [
    {
      name: sns == 'youtube' ? '登録者数' : 'フォロワー数',
      type: 'column',
      data: dataCollumn,
    },
    {
      name: sns == 'youtube' ? '平均再生回数' : 'エンゲージメント率',
      type: 'line',
      data: dataLine,
    },
  ]

  return (
    <>
      <ApexCharts
        options={options}
        series={series}
        type="line"
        height={windowSize > 768 ? '360px' : 'auto'}
      ></ApexCharts>
    </>
  )
}
export default SNSChart
