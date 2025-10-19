(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('cancelType',
        {
            'CAST' : "キャスト都合キャンセル",
            'CLIENT' : "クライアント都合キャンセル"
        });
})();