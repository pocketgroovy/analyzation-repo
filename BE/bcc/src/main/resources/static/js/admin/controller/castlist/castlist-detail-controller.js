(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('CastlistDetailController',
        ["$scope",'$timeout','$modalInstance', 'bootstrapModal', '$q', '$window', '$modal', 'tagcastlist', 'castlistResource',
        function($scope,$timeout,$modalInstance, bootstrapModal, $q, $window, $modal, tagcastlist, castlistResource) {
            var ctrl = this;
            ctrl.showAvailable = {
                0 : "無効",
                1 : "有効",
            };

            //cast-list-controllerから受け渡し
            ctrl.tcl = tagcastlist.cl;
            ctrl.role = tagcastlist.adminRole;
            ctrl.nowDate = new Date();
            //clear cache in cloudfront when change image
            if (ctrl.tcl != null) {
                if (ctrl.tcl.castgenreImage != null){
                	ctrl.tcl.castgenreImage= ctrl.tcl.castgenreImage + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
                if (ctrl.tcl.headerImage != null){
                	ctrl.tcl.headerImage = ctrl.tcl.headerImage + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
                if (ctrl.tcl.ogImage != null){
                	ctrl.tcl.ogImage = ctrl.tcl.ogImage + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
            }

            ctrl.editMessageTitle = "Castlist編集";
            ctrl.editMessage = "Castlistを編集します。よろしいですか？";

            ctrl.deleteMessageTitle = "Castlist削除";
            ctrl.deleteMessage = "Castlistを削除します。よろしいですか？";

            // 編集
            ctrl.edit = function(cl) {
                cl.newFlag = 0;
            	$modal.open({
					templateUrl: 'castlist_edit_modal',
					controller: 'CastlistEditController as ctrl',
					size: 'lg',
					resolve: {
						tagcastlist : function () {
							return {
							    cl: angular.copy(cl)
							}
						}
					}
				});
            };

			// 削除
			ctrl.CastlistReject = function(clid){
				castlistResource.reject({
					id: clid
				},
				function(data){
					bootstrapModal.alert('指定されたCastlistを削除しました。').result.then(function(){
						$modalInstance.dismiss();
						$window.location.reload();
					});
				}, function (err) {
					errorHandler.handle(err);
					console.log(err);
				});
			};


            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }

    }]);
})();
