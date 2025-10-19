(function(){
    'use strict';

    let app = angular.module('BijinApp');
    app.value('searchCastByPurposeValue',
        {
            1: [
                {id: 362, label: '映画・ドラマ'},
                {id: 361, label: '舞台'},
                {id: 482, label: '地上波CM出演'},
                {id: 456, label: 'タレント'}
            ],
            2: [
                {id: 456, label: 'タレント'},
                {id: 358, label: 'お笑い'},
                {id: 357, label: 'ものまね'},
                {id: 355, label: '落語・漫談'},
                {id: 483, label: '地上波番組レギュラー出演'},
                {id: 432, label: 'スポーツコメンテーター'},
                {id: 346, label: 'アナウンサー'}
            ],
            3: [
                {id: 207, label: 'ユーチューバー'}
            ],
            4: [
                {id: 481, label: '講演実績'},
                {id: 338, label: '国際大会出場'},
                {id: 336, label: 'サッカー'},
                {id: 337, label: '野球'},
                {id: 495, label: 'ラグビー'}
            ],
            5: [
                {id: 358, label: 'お笑い'},
                {id: 357, label: 'ものまね'},
                {id: 355, label: '落語・漫談'},
                {id: 241, label: 'MC・司会'},
                {id: 346, label: 'アナウンサー'},
                {id: 274, label: 'クラブDJ'},
                {id: 354, label: 'バンド・シンガー'}
            ],
            6: [
                {id: 316, label: '高身長モデル'},
                {id: 350, label: 'ヘアメイク・メイクアップ'},
                {id: 351, label: 'カメラマン'},
                {id: 247, label: '外国人・ハーフモデル'}
            ],
            7: [
                {id: 367, label: 'インスタグラマー'},
                {id: 366, label: 'アルファツイッタラー'},
                {id: 207, label: 'ユーチューバー'},
                {id: 458, label: '［I］ファッション・コーデ'},
                {id: 375, label: '美容・コスメ'}
            ],
            8: [
                {id: 367, label: 'インスタグラマー'},
                {id: 366, label: 'アルファツイッタラー'},
                {id: 266, label: 'ブロガー'},
                {id: 321, label: 'ママスタグラマー'}
            ],
            9: [
                {id: 379, label: '女性モデル'},
                {id: 251, label: '男性モデル'},
                {id: 431, label: 'ティーン・キッズモデル'}
            ],
            10: [

            ]
        }

    );
})();