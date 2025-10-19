(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('userTypeValue',
                {
                    0 : "全ユーザー",
                    1 : "キャスト",
                    2 : "クライアント",
                    3 : "エンタープライズ"
                });
})();
