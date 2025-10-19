(function () {
    'use strict';

    var app = angular.module('BijinApp');
    app.value('industryGroupValue',
        {
            0: {
                id: 1,
                industryGroupName: '農林・林業',
                hasIndustryType: [
                    {id: 1, name: '農業'},
                    {id: 2, name: '林業'},
                ]
            },
            1: {
                id: 2,
                industryGroupName: '漁業',
                hasIndustryType: [
                    {id: 3, name: '漁業（水産養殖業を除く）'},
                    {id: 4, name: '水産養殖業'},
                ]
            },
            2: {
                id: 3,
                industryGroupName: '鉱業・採石業・砂利採取業',
                hasIndustryType: [
                    {id: 5, name: '鉱業・採石業・砂利採取業'},
                ]
            },
            3: {
                id: 4,
                industryGroupName: '建設業',
                hasIndustryType: [
                    {id: 6, name: '総合工事業'},
                    {id: 7, name: '職別工事業（設備工事業を除く）'},
                    {id: 8, name: '設備工事業'},
                ]
            },
            4: {
                id: 5,
                industryGroupName: '製造業',
                hasIndustryType: [
                    {id: 9, name: '食料品製造業'},
                    {id: 10, name: '飲料・たばこ・飼料製造業'},
                    {id: 11, name: '繊維工業'},
                    {id: 12, name: '木材・木製品製造業（家具を除く）'},
                    {id: 13, name: '家具・装備品製造業'},
                    {id: 14, name: '家具・装備品パルプ・紙・紙加工品製造業'},
                    {id: 15, name: '印刷・同関連業'},
                    {id: 16, name: '化学工業'},
                    {id: 17, name: '石油製品・石炭製品製造業'},
                    {id: 18, name: 'プラスチック製品製造業（別掲を除く）'},
                    {id: 19, name: 'ゴム製品製造業'},
                    {id: 20, name: 'なめし革・同製品・毛皮製造業'},
                    {id: 21, name: '窯業・土石製品製造業'},
                    {id: 22, name: '鉄鋼業'},
                    {id: 23, name: '非鉄金属製造業'},
                    {id: 24, name: '金属製品製造業'},
                    {id: 25, name: 'はん用機械器具製造業'},
                    {id: 26, name: '生産用機械器具製造業'},
                    {id: 27, name: '業務用機械器具製造業'},
                    {id: 28, name: '電子部品・デバイス・電子回路製造業'},
                    {id: 29, name: '電気機械器具製造業'},
                    {id: 30, name: '情報通信機械器具製造業'},
                    {id: 31, name: '輸送用機械器具製造業'},
                    {id: 32, name: 'その他の製造業'},
                ]
            },
            5: {
                id: 6,
                industryGroupName: '電気・ガス・熱供給・水道業',
                hasIndustryType: [
                    {id: 33, name: '電気業'},
                    {id: 34, name: 'ガス業'},
                    {id: 35, name: '熱供給業'},
                    {id: 36, name: '水道業'},
                ]
            },
            6: {
                id: 7,
                industryGroupName: '情報通信業',
                hasIndustryType: [
                    {id: 37, name: '通信業'},
                    {id: 38, name: '放送業'},
                    {id: 39, name: '情報サービス業'},
                    {id: 40, name: 'インターネット附随サービス業'},
                    {id: 41, name: '映像・音声・文字情報制作業'},
                ]
            },
            7: {
                id: 8,
                industryGroupName: '運輸業・郵便業',
                hasIndustryType: [
                    {id: 42, name: '鉄道業'},
                    {id: 43, name: '道路旅客運送業'},
                    {id: 44, name: '道路貨物運送業'},
                    {id: 45, name: '水運業'},
                    {id: 46, name: '航空運輸業'},
                    {id: 47, name: '倉庫業'},
                    {id: 48, name: '運輸に附帯するサービス業'},
                    {id: 49, name: '郵便業（信書便事業を含む）'},
                ]
            },
            8: {
                id: 9,
                industryGroupName: '卸売業・小売業',
                hasIndustryType: [
                    {id: 50, name: '各種商品卸売業'},
                    {id: 51, name: '繊維・衣服等卸売業'},
                    {id: 52, name: '飲食料品卸売業'},
                    {id: 53, name: '建築材料・鉱物・金属材料等卸売業'},
                    {id: 54, name: '機械器具卸売業'},
                    {id: 55, name: 'その他の卸売業'},
                    {id: 56, name: '各種商品小売業'},
                    {id: 57, name: '織物・衣服・身の回り品小売業'},
                    {id: 58, name: '飲食料品小売業'},
                    {id: 59, name: '機械器具小売業'},
                    {id: 60, name: 'その他の小売業'},
                    {id: 61, name: '無店舗小売業'},
                ]
            },
            9: {
                id: 10,
                industryGroupName: '金融業・保険業',
                hasIndustryType: [
                    {id: 62, name: '銀行業'},
                    {id: 63, name: '協同組織金融業'},
                    {id: 64, name: '貸金業・クレジットカード業等非預金信用機関'},
                    {id: 65, name: '金融商品取引業・商品先物取引業'},
                    {id: 66, name: '補助的金融業等'},
                    {id: 67, name: '保険業（保険媒介代理業・保険サービス業を含む）'},
                ]
            },
            10: {
                id: 11,
                industryGroupName: '不動産業・物品賃貸業',
                hasIndustryType: [
                    {id: 68, name: '不動産取引業'},
                    {id: 69, name: '不動産賃貸業・管理業'},
                    {id: 70, name: '物品賃貸業'},
                ]
            },
            11: {
                id: 12,
                industryGroupName: '学術研究・専門・技術サービス業',
                hasIndustryType: [
                    {id: 71, name: '学術・開発研究機関'},
                    {id: 72, name: '専門サービス業（他に分類されないもの）'},
                    {id: 73, name: '広告業'},
                    {id: 74, name: '技術サービス業（他に分類されないもの）'},
                ]
            },
            12: {
                id: 13,
                industryGroupName: '宿泊業・飲食サービス業',
                hasIndustryType: [
                    {id: 75, name: '宿泊業'},
                    {id: 76, name: '飲食店'},
                    {id: 77, name: '持ち帰り・配達飲食サービス業'},
                ]
            },
            13: {
                id: 14,
                industryGroupName: '生活関連サービス業・娯楽業',
                hasIndustryType: [
                    {id: 78, name: '洗濯・理容・美容・浴場業'},
                    {id: 79, name: 'その他の生活関連サービス業'},
                    {id: 80, name: '娯楽業'},
                ]
            },
            14: {
                id: 15,
                industryGroupName: '教育・学習支援業',
                hasIndustryType: [
                    {id: 81, name: '学校教育'},
                    {id: 82, name: 'その他の教育・学習支援業'},
                ]
            },
            15: {
                id: 16,
                industryGroupName: '医療・福祉',
                hasIndustryType: [
                    {id: 83, name: '医療業'},
                    {id: 84, name: '保健衛生'},
                    {id: 85, name: '社会保険・社会福祉・介護事業'},
                ]
            },
            16: {
                id: 17,
                industryGroupName: '複合サービス事業',
                hasIndustryType: [
                    {id: 86, name: '郵便局'},
                    {id: 87, name: '協同組合（他に分類されないもの）'},
                ]
            },
            17: {
                id: 18,
                industryGroupName: 'サービス業（他に分類されないもの）',
                hasIndustryType: [
                    {id: 88, name: '廃棄物処理業'},
                    {id: 89, name: '自動車整備業'},
                    {id: 90, name: '機械等修理業（別掲を除く）'},
                    {id: 91, name: '職業紹介・労働者派遣業'},
                    {id: 92, name: 'その他の事業サービス業'},
                    {id: 93, name: '政治・経済・文化団体'},
                    {id: 94, name: '宗教'},
                    {id: 95, name: 'その他のサービス業'},
                    {id: 96, name: '外国公務'},
                ]
            },
            18: {
                id: 19,
                industryGroupName: '公務（他に分類されるものを除く）',
                hasIndustryType: [
                    {id: 97, name: '国家公務'},
                    {id: 98, name: '地方公務'},
                ]
            },
            19: {
                id: 20,
                industryGroupName: '分類不能の産業',
                hasIndustryType: [
                    {id: 99, name: '分類不能の産業'},
                ]
            },
        });
})();