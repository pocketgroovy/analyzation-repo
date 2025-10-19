(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('noticeGenreValue', {
//        0: 'news',
//        1: 'info',
//        2: 'alert'
        0: 'サイトに関するニュース',
        1: 'サービスに関するお知らせ',
        2: '重要アナウンス'
    });
})();
