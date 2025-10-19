(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('offerStatusForClient', {
        0: '申請中', 
        1: '取り下げ', 
        2: '不成立', 
        3: '辞退',
        4: '不成立', 
        5: '否認',
        6: 'オファー中', 
        7: 'キャスト検討中', 
        8: 'キャスト承諾',
        9: '合格候補（未決済）', 
        10: '成立（合格）'
    });
})();