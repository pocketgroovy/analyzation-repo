(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('subscriberStatusForClient',  
                {
                   0 : "未判定",
                   1 : "辞退", // 未使用
                   2 : "決済待ち",
                   3 : "検討中",
                   4 : "不採用",
                   5 : "起用確定"
                });
})();