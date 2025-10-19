(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.service('settlementOrderService', function() {

        /**
         * 指定日時から消費税を返す。
         * （過去の案件の税率も一律に変更しないように）
         *
         * @param date
         * @returns {boolean}
         */
        this.getConsumptionTax = function(date) {

            if (date == null) {
                return {0: 0.10};
            } else {

                // 入力日付
                var inputDate = new Date(date);

                // 基準日付
                var compareDate = this.getCompareDate();

                if (inputDate < compareDate) {
                    return {0: 0.08};
                } else {
                    return {0: 0.10};
                }
            }
        }

        /**
         * 基準日付取得
         *
         * @returns {Date}
         */
        this.getCompareDate = function() {
            var compareDate = new Date(2019, 8, 30, 0, 0, 0);
            return compareDate;
        }

    });
})();