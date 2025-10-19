(function () {
    'use strict';

    let app = angular.module('BijinApp');
    app.value('searchCastGenreValue',
        {

            0: {
                label: 'おすすめ',
                hasGenre: [
                    { id: 553, label: 'プロキャスト' }
                ]
            },
            1: {
                label: 'モデル',
                hasGenre: [
                    { id: 930, label: '女性モデル' },
                    { id: 931, label: '男性モデル' },
                    { id: 932, label: '外国人・ハーフモデル' },
                    { id: 933, label: 'ママモデル' },
                    { id: 934, label: 'ティーン・キッズモデル' },
                    { id: 935, label: 'ミセス・シニアモデル' },
                    { id: 936, label: 'グラビアモデル' },
                    { id: 937, label: 'パーツモデル' },
                    { id: 938, label: 'その他モデル' },
                ],
            },
            2: {
                label: '俳優',
                hasGenre: [
                    { id: 939, label: '映画・ドラマ' },
                    { id: 940, label: '舞台' },
                    { id: 941, label: '子役' },
                    { id: 942, label: '声優・ナレーター' },
                    { id: 943, label: 'その他　俳優' },
                ],
            },
            3: {
                label: 'タレント・芸人',
                hasGenre: [
                    { id: 944, label: 'タレント' },
                    { id: 945, label: 'お笑い芸人' },
                    { id: 946, label: '落語・漫談・伝統芸能' },
                    { id: 947, label: 'ものまね' },
                    { id: 948, label: 'その他芸人・タレント' },
                ],
            },
            4: {
                label: 'アスリート',
                hasGenre: [
                    { id: 949, label: '野球' },
                    { id: 950, label: 'サッカー' },
                    { id: 951, label: 'バスケット' },
                    { id: 952, label: '格闘技' },
                    { id: 953, label: 'その他 アスリート' },
                ],
            },
            5: {
                label: 'パフォーマー',
                hasGenre: [
                    { id: 954, label: '音楽家・ミュージシャン' },
                    { id: 955, label: 'アイドル' },
                    { id: 956, label: 'ダンサー・振り付け' },
                    { id: 957, label: 'ライバー' },
                    { id: 958, label: 'その他 パフォーマー' },
                ],
            },
            6: {
                label: 'クリエイター',
                hasGenre: [
                    { id: 959, label: 'カメラ・映像クリエイター' },
                    { id: 960, label: 'ファッション・スタイリスト' },
                    { id: 961, label: 'ヘアメイク・メイクアップ' },
                    { id: 962, label: '作家・ライター・エディター' },
                    { id: 963, label: '漫画家・イラストレーター' },
                    { id: 964, label: 'その他クリエイター' },
                ],
            },
            8: {
                label: 'スペシャリスト',
                hasGenre: [
                    { id: 965, label: 'アナウンサー・MC・司会' },
                    { id: 966, label: '美容家' },
                    { id: 967, label: 'トレーナー・インストラクター' },
                    { id: 968, label: '料理家' },
                    { id: 969, label: 'ビジネス・経営者' },
                    { id: 1056, label: '気象予報・防災' },
                    { id: 970, label: 'その他 スペシャリスト' },
                ],
            },
            9: {
                label: '投稿ジャンル',
                hasGenre: [
                    { id: 971, label: '美容・コスメ' },
                    { id: 972, label: 'ファッション' },
                    { id: 973, label: 'メンズファッション' },
                    { id: 974, label: 'ファミリー・キッズ' },
                    { id: 975, label: 'インテリア・キッチン' },
                    { id: 976, label: '料理・グルメ' },
                    { id: 977, label: 'スポーツ' },
                    { id: 978, label: 'トレーニング・ダイエット' },
                    { id: 979, label: '旅行' },
                    { id: 980, label: 'アウトドア' },
                    { id: 981, label: '家電・ガジェット' },
                    { id: 982, label: 'カメラ・写真' },
                    { id: 983, label: '音楽・歌・ダンス' },
                    { id: 984, label: 'サブカルチャー' },
                    { id: 985, label: '節約・資産運用' },
                    { id: 986, label: '勉強・語学' },
                    { id: 987, label: 'ペット・動物' },
                    { id: 988, label: 'カップル' },
                    { id: 989, label: 'グラビア' },
                    { id: 990, label: '海外向け' },
                ],
            }
        });
})();