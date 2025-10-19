(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('castTypeValue',
        [
            {key:2, value:"モデル"},
            {key:4, value:"タレント/著名人"},
            {key:5 ,value:"インフルエンサー"},
            {key:6 ,value:"専門家/スペシャリスト"},
            {key:7 ,value:"アーティスト"}
        ]);
})();