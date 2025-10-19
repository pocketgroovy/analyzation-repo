(function(){
    'use strict';

    let app = angular.module('BijinApp');
    app.value('searchCastByPurposeCategoryValue',
        [
            {id: 1, label: 'CM制作'},
            {id: 2, label: '番組制作'},
            {id: 3, label: 'ユーチューブ制作'},
            {id: 4, label: '講演会・特別講師'},
            {id: 5, label: 'イベント・催事'},
            {id: 6, label: 'WEBコンテンツ制作'},
            {id: 7, label: 'SNSマーケティング'},
            {id: 8, label: 'モニター・サンプリング'},
            {id: 9, label: 'オーディション'},
            {id: 10, label: '集客・動員'}
        ]
    );
})();