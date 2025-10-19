(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('ImageConfirmDeleteModalController',
        ['$scope', '$modalInstance', '$window', 'draftDetail', 'imageName', 'isUpdate', 'isStart',
            function ($scope, $modalInstance, $window, draftDetail, imageName, isUpdate, isStart) {
                var ctrl = this;
                ctrl.draftDetail = draftDetail;
                ctrl.isUpdate = isUpdate;
                ctrl.isStart = isStart;
                ctrl.isUpdateNew = []


                ctrl.deleteImage = async function () {
                    if (ctrl.isStart) {
                        const imageList = await ctrl.getImageBlob();
                        for (let i = 0; i < imageList.length; i++) {
                            window.imgArray.push({
                                file: imageList.at(i),
                                url: `/uploaded/snsdraft/${ctrl.draftDetail.snsPostDraftId}/images/${ctrl.draftDetail.imageList[i]}`,
                                alt: ''
                            })
                            ctrl.isUpdate.push(ctrl.draftDetail.imageList[i].split('.')[1])
                        }
                    }
                    window.imgArray = ctrl.removeImage(imageName)
                    $modalInstance.close();
                    document.getElementsByClassName('lb-close')[0].click()
                };

                ctrl.removeImage = function (name) {
                    let imgArray = window.imgArray.filter((item, index) => {
                        if (item && item.url.includes(name)) {
                            document.getElementsByClassName('upload__img-box')[index].remove()
                        }
                        return item && !item.url.includes(name)
                    })
                    return imgArray
                }

                // キャンセル
                ctrl.dismiss = async function () {
                    if (ctrl.isStart) {
                        const imageList = await ctrl.getImageBlob();
                        for (let i = 0; i < imageList.length; i++) {
                            window.imgArray.push({
                                file: imageList.at(i),
                                url: `/uploaded/snsdraft/${ctrl.draftDetail.snsPostDraftId}/images/${ctrl.draftDetail.imageList[i]}`,
                                alt: ''
                            })
                            ctrl.isUpdate.push(ctrl.draftDetail.imageList[i].split('.')[1])
                        }
                    }
                    $modalInstance.dismiss();
                }

                ctrl.getImageBlob = async function () {
                    const imgs = document.getElementsByClassName("img-bg");
                    let arr = new Array();
                    for (let i = 0; i < imgs.length; i++) {
                        let fileName = 'my-image' + i + '.png';
                        const canvas = document.createElement('canvas');
                        canvas.width = imgs.item(i).naturalWidth;
                        canvas.height = imgs.item(i).naturalHeight;

                        // Draw the image onto the canvas
                        const ctx = canvas.getContext('2d');
                        ctx.drawImage(imgs.item(i), 0, 0);

                        // Convert the canvas to a Blob
                        const blob = await new Promise(resolve => canvas.toBlob(resolve));
                        // Convert the Blob to a File object
                        const file = new File([blob], fileName, { type: 'image/png' });

                        // Do something with the File object
                        arr.push(file);
                    }
                    return arr;
                }
            }
        ]);
})();