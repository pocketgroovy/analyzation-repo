(function(){
    'use strict';

  var app = angular.module('BijinApp');
    app.value('offerStatusForCast',  
                {
                    0: '事務局承認待ち',
                    1: '取り下げ',
                    2: '不成立',
                    3: '辞退',
                    4: '不成立',
                    6: '回答待ち',
                    7: 'キャスト検討中',
                    8: '承諾（選考待ち）',
                    9: '承諾中/合格候補',
                    10: '成立（合格）'
                });
})();
