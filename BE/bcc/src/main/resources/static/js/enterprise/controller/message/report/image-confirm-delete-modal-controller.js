(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('ImageConfirmDeleteModalController',
        ['$modalInstance', '$window', 'reportDetail', 'imgArray', 'imageName', 'isUpdate', 'enterpriseSnsDraftResource',
            function ($modalInstance, $window, reportDetail, imgArray, imageName, isUpdate, enterpriseSnsDraftResource) {
                var ctrl = this;
                ctrl.reportDetail = reportDetail;
                ctrl.imgArray = imgArray;
                ctrl.isUpdate = isUpdate;

                ctrl.deleteImage = function() {
                    window.newImgArray = ctrl.removeImage(imageName)
                    $modalInstance.close();
                    document.getElementsByClassName('lb-close')[0].click()
                };

                ctrl.removeImage = function (name) {
                    let imgArray = ctrl.imgArray.filter((item, index) => {
                        if(item && item.url.includes(name)){
                            document.getElementsByClassName('upload__img-box')[index].remove()
                        }
                        return item && !item.url.includes(name)
                    })
                    return imgArray
                }

                // キャンセル
                ctrl.dismiss = function () {
                    $modalInstance.dismiss();
                }
            }
        ]);
})();