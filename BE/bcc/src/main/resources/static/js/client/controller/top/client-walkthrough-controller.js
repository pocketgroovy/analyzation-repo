(function() {
    'use strict';
    var app = angular.module('BijinApp');
    app.controller('ClientWalkthroughController', [ '$scope', '$modalInstance',
        function($scope, $modalInstance) {
        var ctrl = this;
        ctrl.currentPage = 1;

        //ページ遷移
        ctrl.pageMove = function(target) {
            //存在しないページ番号ならモーダルを閉じる
            if (target < 1 || target > 7) {
                $modalInstance.dismiss();
            }
            ctrl.currentPage = target;
        }

        // キャンセル
        ctrl.dismiss = function () {
            $modalInstance.dismiss();
        }

    }]);
})();