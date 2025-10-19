(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('clientSelectPaymentmethod',
                {
                    "カード決済" : "カード決済",
                    "請求書発行" : "請求書発行"
                });
})();
