(function(){
    'use strict';

    var app = angular.module('BijinApp');
                                            
    // 画面表示用案件ステータス（client）
    app.value('draftStatusDisplayValue',
            {
                1 : "未回答",
                2 : "確認完了",
                3 : "修正依頼（再提出）",
                4 : "修正依頼（再提出不要）",
            });
})();