(function(){
    'use strict';

    let app = angular.module('BijinApp');

    app.controller('SettingVideoController',
        ['$modalInstance',
            function($modalInstance) {

                let ctrl = this;
                // キャンセル
                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                }
            }

        ]);
})();
