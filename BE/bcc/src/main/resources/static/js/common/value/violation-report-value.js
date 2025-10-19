(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('violationReportValue',
                {
                    0 : "当サイトを介さない仕事依頼",
                    1 : "個人的な連絡先交換依頼",
                    2 : "外部サービスへの勧誘行為",
                    3 : "事前に提示されていない条件の追加要求",
					4 : "公序良俗に反する要求",
					5 : "その他利用規約違反"
                });
})();
