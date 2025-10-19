(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('settlementStatusValue',
                {
                   0: "--",
                   1: "未評価",
                   2: "評価完了",
                });
})();
